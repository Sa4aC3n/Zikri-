package com.example.core.notifications

import android.app.NotificationChannelGroup
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import kotlin.random.Random

enum class SoundSelectionMode(val id: String, val titleAr: String) {
    SMART_RANDOM("SMART_RANDOM", "عشوائي ذكي (نغمة مختلفة لكل إشعار)"),
    FIXED("FIXED", "نغمة ثابتة محددة");

    companion object {
        fun fromId(id: String?): SoundSelectionMode {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: SMART_RANDOM
        }
    }
}

data class NotificationSoundSettings(
    val soundEnabled: Boolean = true,
    val selectionMode: SoundSelectionMode = SoundSelectionMode.SMART_RANDOM,
    val avoidImmediateRepeat: Boolean = true,
    val fixedTone: DhikrNotificationTone = DhikrNotificationTone.DEFAULT,
    val lastUsedTone: DhikrNotificationTone? = null
)

/**
 * Thread-safe, offline, persistent Shuffle-Bag Notification Sound Selection Engine.
 *
 * Key guarantees:
 * 1. Balanced Shuffle Bag: consumes all available tones before repeating any tone.
 * 2. No Immediate Repeat: when refilling a fresh shuffled bag, guarantees the first tone
 *    of the next cycle never equals [lastUsedTone] when >= 2 tones are available.
 * 3. Persistent across app restarts & device reboots via SharedPreferences.
 * 4. Resilient to missing raw resources or user-muted Android 8+ notification channels.
 * 5. Schedule-time binding via [EXTRA_NOTIFICATION_TONE_ID] so each scheduled alarm gets
 *    its own pre-selected tone & matching Android 8+ NotificationChannel.
 */
object SmartNotificationSoundEngine {

    const val EXTRA_NOTIFICATION_TONE_ID = "extra_zikri_notification_tone_id"
    const val CHANNEL_GROUP_ID = "zikri_smart_notification_sounds_group"
    const val CHANNEL_GROUP_NAME_AR = "أصوات إشعارات ذِكري الذكية"

    private const val PREFS_NAME = "zikri_smart_sound_engine_prefs"
    private const val KEY_SOUND_ENABLED = "sound_enabled"
    private const val KEY_SELECTION_MODE = "selection_mode"
    private const val KEY_AVOID_IMMEDIATE_REPEAT = "avoid_immediate_repeat"
    private const val KEY_LAST_USED_TONE_ID = "last_used_tone_id"
    private const val KEY_SHUFFLE_BAG = "shuffle_bag_ids"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    @Synchronized
    fun getSettings(context: Context): NotificationSoundSettings {
        val p = prefs(context)
        return NotificationSoundSettings(
            soundEnabled = p.getBoolean(KEY_SOUND_ENABLED, true),
            selectionMode = SoundSelectionMode.fromId(p.getString(KEY_SELECTION_MODE, null)),
            avoidImmediateRepeat = p.getBoolean(KEY_AVOID_IMMEDIATE_REPEAT, true),
            fixedTone = DhikrNotificationSoundCatalog.getSelectedTone(context),
            lastUsedTone = DhikrNotificationTone.fromIdOrNull(p.getString(KEY_LAST_USED_TONE_ID, null))
        )
    }

    @Synchronized
    fun setSoundEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply()
    }

    @Synchronized
    fun setSelectionMode(context: Context, mode: SoundSelectionMode) {
        prefs(context).edit().putString(KEY_SELECTION_MODE, mode.id).apply()
    }

    @Synchronized
    fun setAvoidImmediateRepeat(context: Context, avoid: Boolean) {
        prefs(context).edit().putBoolean(KEY_AVOID_IMMEDIATE_REPEAT, avoid).apply()
    }

    @Synchronized
    fun setFixedTone(context: Context, tone: DhikrNotificationTone) {
        DhikrNotificationSoundCatalog.setSelectedTone(context, tone)
    }

    @Synchronized
    fun resetToDefaults(context: Context) {
        DhikrNotificationSoundCatalog.setSelectedTone(context, DhikrNotificationTone.DEFAULT)
        prefs(context).edit()
            .putBoolean(KEY_SOUND_ENABLED, true)
            .putString(KEY_SELECTION_MODE, SoundSelectionMode.SMART_RANDOM.id)
            .putBoolean(KEY_AVOID_IMMEDIATE_REPEAT, true)
            .remove(KEY_SHUFFLE_BAG)
            .remove(KEY_LAST_USED_TONE_ID)
            .apply()
    }

    /**
     * Ensures the bounded Android 8+ NotificationChannelGroup exists without modifying or
     * deleting user-configured notification channels.
     */
    fun ensureChannelGroup(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        runCatching {
            manager.createNotificationChannelGroup(
                NotificationChannelGroup(CHANNEL_GROUP_ID, CHANNEL_GROUP_NAME_AR)
            )
        }
    }

    /**
     * Selects the next tone to bind to a scheduled or immediate notification.
     * - Respects FIXED vs SMART_RANDOM mode.
     * - Filters out unavailable raw resources and optionally user-muted channels.
     * - Persists shuffle bag & last-used tone atomically for reboot durability.
     */
    @Synchronized
    fun selectNextTone(
        context: Context,
        channelIdBuilder: ((DhikrNotificationTone) -> String)? = null,
        random: Random = Random.Default
    ): DhikrNotificationTone {
        val settings = getSettings(context)
        val available = availablePlayableTones(context, channelIdBuilder)

        if (settings.selectionMode == SoundSelectionMode.FIXED) {
            val chosen = if (settings.fixedTone in available) {
                settings.fixedTone
            } else {
                available.firstOrNull() ?: DhikrNotificationTone.DEFAULT
            }
            prefs(context).edit().putString(KEY_LAST_USED_TONE_ID, chosen.id).apply()
            return chosen
        }

        if (available.isEmpty()) {
            return DhikrNotificationTone.DEFAULT
        }
        if (available.size == 1) {
            val single = available.first()
            prefs(context).edit().putString(KEY_LAST_USED_TONE_ID, single.id).apply()
            return single
        }

        val p = prefs(context)
        val lastUsed = settings.lastUsedTone
        val availableSet = available.toHashSet()

        // Load persisted shuffle bag and keep only currently valid/unmuted tones
        val bag = p.getString(KEY_SHUFFLE_BAG, "")
            .orEmpty()
            .split(",")
            .mapNotNull { DhikrNotificationTone.fromIdOrNull(it.trim()) }
            .filter { it in availableSet }
            .toMutableList()

        if (bag.isEmpty()) {
            bag.addAll(available)
            bag.shuffle(random)
        }

        // Enforce no immediate repeat across bag boundaries (or if bag head matches lastUsed)
        if (settings.avoidImmediateRepeat && lastUsed != null && bag.first() == lastUsed) {
            val swapIndex = bag.indexOfFirst { it != lastUsed }
            if (swapIndex > 0) {
                val tmp = bag[0]
                bag[0] = bag[swapIndex]
                bag[swapIndex] = tmp
            } else {
                // Only element left in bag was lastUsed: refill fresh shuffled bag excluding lastUsed at head
                bag.clear()
                bag.addAll(available)
                bag.shuffle(random)
                val altIdx = bag.indexOfFirst { it != lastUsed }
                if (altIdx > 0) {
                    val tmp = bag[0]
                    bag[0] = bag[altIdx]
                    bag[altIdx] = tmp
                }
            }
        }

        val picked = bag.removeAt(0)
        p.edit()
            .putString(KEY_SHUFFLE_BAG, bag.joinToString(",") { it.id })
            .putString(KEY_LAST_USED_TONE_ID, picked.id)
            .apply()
        return picked
    }

    /**
     * Resolves a tone that was pre-bound at alarm schedule time via [EXTRA_NOTIFICATION_TONE_ID],
     * falling back gracefully to [selectNextTone] if the extra is absent or unavailable.
     */
    fun resolveBoundOrSelectNext(
        context: Context,
        boundToneId: String?,
        channelIdBuilder: ((DhikrNotificationTone) -> String)? = null
    ): DhikrNotificationTone {
        val preBound = DhikrNotificationTone.fromIdOrNull(boundToneId)
        if (preBound != null && DhikrNotificationSoundCatalog.isResourceAvailable(context, preBound)) {
            if (!isChannelMuted(context, channelIdBuilder?.invoke(preBound))) {
                return preBound
            }
        }
        return selectNextTone(context, channelIdBuilder)
    }

    fun isChannelMuted(context: Context, channelId: String?): Boolean {
        if (channelId.isNullOrBlank() || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        val manager = context.applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return false
        val channel = manager.getNotificationChannel(channelId) ?: return false
        return channel.importance == NotificationManager.IMPORTANCE_NONE
    }

    private fun availablePlayableTones(
        context: Context,
        channelIdBuilder: ((DhikrNotificationTone) -> String)?
    ): List<DhikrNotificationTone> {
        val existingResources = DhikrNotificationTone.entries.filter {
            DhikrNotificationSoundCatalog.isResourceAvailable(context, it)
        }.ifEmpty { DhikrNotificationTone.entries }

        if (channelIdBuilder == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return existingResources
        }
        val unmuted = existingResources.filter { !isChannelMuted(context, channelIdBuilder(it)) }
        return unmuted.ifEmpty { existingResources }
    }
}
