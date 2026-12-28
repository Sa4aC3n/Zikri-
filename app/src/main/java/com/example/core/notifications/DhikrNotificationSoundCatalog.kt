package com.example.core.notifications

import android.content.ContentResolver
import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import androidx.annotation.RawRes
import com.example.R

/**
 * Bundled compressed Dhikr audio tones for all Zikri offline notifications
 * (Prayer Times, Duha/Qiyam/Nawafil, Fasting Reminders, and Daily Worship Tracker).
 */
enum class DhikrNotificationTone(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    @param:RawRes val rawResId: Int,
    val rawResName: String
) {
    TASBIH_FULL(
        id = "TASBIH_FULL",
        titleAr = "سبحان الله والحمد لله والله أكبر",
        subtitleAr = "ذكر صوتي كامل مريح (10 ثوانٍ)",
        rawResId = R.raw.dhikr_tone_tasbih_full,
        rawResName = "dhikr_tone_tasbih_full"
    ),
    LA_ILAHA_ILLALLAH(
        id = "LA_ILAHA_ILLALLAH",
        titleAr = "لا إله إلا الله",
        subtitleAr = "تهليل هادئ وموجز (ثانيتان)",
        rawResId = R.raw.dhikr_tone_la_ilaha_illallah,
        rawResName = "dhikr_tone_la_ilaha_illallah"
    ),
    ALLAHU_AKBAR(
        id = "ALLAHU_AKBAR",
        titleAr = "الله أكبر",
        subtitleAr = "تكبير مختصر وواضح (ثانية واحدة)",
        rawResId = R.raw.dhikr_tone_allahu_akbar,
        rawResName = "dhikr_tone_allahu_akbar"
    ),
    SUBBUH_QUDDUS(
        id = "SUBBUH_QUDDUS",
        titleAr = "سبوح قدوس رب الملائكة والروح",
        subtitleAr = "تسبيح ملائكي خاشع (7 ثوانٍ)",
        rawResId = R.raw.dhikr_tone_subbuh_quddus,
        rawResName = "dhikr_tone_subbuh_quddus"
    ),
    SUBHANALLAH_WABIHAMDIHI(
        id = "SUBHANALLAH_WABIHAMDIHI",
        titleAr = "سبحان الله وبحمده، سبحان الله العظيم",
        subtitleAr = "كلمتان خفيفتان على اللسان (5 ثوانٍ)",
        rawResId = R.raw.dhikr_tone_subhanallah_wabihamdihi,
        rawResName = "dhikr_tone_subhanallah_wabihamdihi"
    ),
    SALLI_ALA_MUHAMMAD(
        id = "SALLI_ALA_MUHAMMAD",
        titleAr = "صلّ على محمد ﷺ",
        subtitleAr = "تذكير بالصلاة على النبي ﷺ (9 ثوانٍ)",
        rawResId = R.raw.dhikr_tone_salli_ala_muhammad,
        rawResName = "dhikr_tone_salli_ala_muhammad"
    ),
    SUBHAN_ALMALIK(
        id = "SUBHAN_ALMALIK",
        titleAr = "سبحان الملك القدوس",
        subtitleAr = "ذكر مبارك خفيف وموجز (4 ثوانٍ)",
        rawResId = R.raw.dhikr_tone_subhan_almalik,
        rawResName = "dhikr_tone_subhan_almalik"
    ),
    SUBHANAKA_ALLAHUMMA(
        id = "SUBHANAKA_ALLAHUMMA",
        titleAr = "سبحانك اللهم وبحمدك",
        subtitleAr = "تسبيح وتنزيه هادئ (4 ثوانٍ)",
        rawResId = R.raw.dhikr_tone_subhanaka_allahumma,
        rawResName = "dhikr_tone_subhanaka_allahumma"
    );

    val channelSuffix: String
        get() = id.lowercase()

    companion object {
        val DEFAULT: DhikrNotificationTone = TASBIH_FULL

        fun fromId(id: String?): DhikrNotificationTone {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: DEFAULT
        }
    }
}

object DhikrNotificationSoundCatalog {

    private const val PREFS_NAME = "zikri_notification_sound_prefs"
    private const val KEY_SELECTED_TONE = "selected_dhikr_tone_id"

    @Volatile
    private var previewPlayer: MediaPlayer? = null

    fun soundUriFor(context: Context, tone: DhikrNotificationTone): Uri {
        return Uri.parse(
            "${ContentResolver.SCHEME_ANDROID_RESOURCE}://${context.packageName}/${tone.rawResId}"
        )
    }

    fun notificationAudioAttributes(): AudioAttributes {
        return AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
    }

    fun getSelectedTone(context: Context): DhikrNotificationTone {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return DhikrNotificationTone.fromId(prefs.getString(KEY_SELECTED_TONE, null))
    }

    fun setSelectedTone(context: Context, tone: DhikrNotificationTone) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_SELECTED_TONE, tone.id).apply()
    }

    fun playPreview(context: Context, tone: DhikrNotificationTone): Boolean {
        stopPreview()
        return try {
            val player = MediaPlayer.create(context.applicationContext, tone.rawResId) ?: return false
            player.setAudioAttributes(notificationAudioAttributes())
            player.setOnCompletionListener { completed ->
                runCatching { completed.release() }
                if (previewPlayer === completed) {
                    previewPlayer = null
                }
            }
            previewPlayer = player
            player.start()
            true
        } catch (_: Exception) {
            stopPreview()
            false
        }
    }

    fun stopPreview() {
        val active = previewPlayer
        previewPlayer = null
        if (active != null) {
            runCatching {
                if (active.isPlaying) {
                    active.stop()
                }
            }
            runCatching { active.release() }
        }
    }
}
