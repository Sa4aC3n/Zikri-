package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.notifications.DhikrNotificationSoundCatalog
import com.example.core.notifications.DhikrNotificationTone
import com.example.core.notifications.SmartNotificationSoundEngine
import com.example.core.notifications.SoundSelectionMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "zikri_settings")

class PreferencesRepository(private val context: Context) {

    companion object {
        val KEY_DARK_MODE = stringPreferencesKey("theme_mode") // "SYSTEM", "LIGHT", "DARK"
        val KEY_THEME_PALETTE = stringPreferencesKey("theme_palette") // "EMERALD", "GOLD", "SAPPHIRE", "ROSE", "TURQUOISE"
        val KEY_GLOWING_ENABLED = booleanPreferencesKey("glowing_enabled")
        val KEY_FONT_SIZE_SCALE = floatPreferencesKey("font_size_scale") // 1.0f, 1.15f, 1.3f
        val KEY_VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val KEY_SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val KEY_NOTIFICATION_SOUND_ENABLED = booleanPreferencesKey("notification_sound_enabled")
        val KEY_NOTIFICATION_SOUND_MODE = stringPreferencesKey("notification_sound_mode")
        val KEY_AVOID_TONE_REPEAT = booleanPreferencesKey("notification_avoid_tone_repeat")
        val KEY_NOTIFICATION_TONE = stringPreferencesKey("notification_dhikr_tone")
        val KEY_NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val KEY_MORNING_TIME = stringPreferencesKey("morning_reminder_time")
        val KEY_EVENING_TIME = stringPreferencesKey("evening_reminder_time")
        val KEY_SLEEP_TIME = stringPreferencesKey("sleep_reminder_time")
    }

    val themeMode: Flow<String> = context.dataStore.data.map { it[KEY_DARK_MODE] ?: "LIGHT" }
    val themePalette: Flow<String> = context.dataStore.data.map { it[KEY_THEME_PALETTE] ?: "EMERALD" }
    val isGlowingEnabled: Flow<Boolean> = context.dataStore.data.map { it[KEY_GLOWING_ENABLED] ?: true }
    val fontSizeScale: Flow<Float> = context.dataStore.data.map { it[KEY_FONT_SIZE_SCALE] ?: 1.0f }
    val isVibrationEnabled: Flow<Boolean> = context.dataStore.data.map { it[KEY_VIBRATION_ENABLED] ?: true }
    val isSoundEnabled: Flow<Boolean> = context.dataStore.data.map { it[KEY_SOUND_ENABLED] ?: false }
    val isNotificationSoundEnabled: Flow<Boolean> = context.dataStore.data.map {
        it[KEY_NOTIFICATION_SOUND_ENABLED] ?: SmartNotificationSoundEngine.getSettings(context).soundEnabled
    }
    val notificationSoundMode: Flow<String> = context.dataStore.data.map {
        it[KEY_NOTIFICATION_SOUND_MODE] ?: SmartNotificationSoundEngine.getSettings(context).selectionMode.id
    }
    val avoidImmediateToneRepeat: Flow<Boolean> = context.dataStore.data.map {
        it[KEY_AVOID_TONE_REPEAT] ?: SmartNotificationSoundEngine.getSettings(context).avoidImmediateRepeat
    }
    val notificationTone: Flow<String> = context.dataStore.data.map {
        it[KEY_NOTIFICATION_TONE] ?: DhikrNotificationSoundCatalog.getSelectedTone(context).id
    }
    val isNotificationsEnabled: Flow<Boolean> = context.dataStore.data.map { it[KEY_NOTIFICATIONS_ENABLED] ?: true }
    val morningTime: Flow<String> = context.dataStore.data.map { it[KEY_MORNING_TIME] ?: "06:00" }
    val eveningTime: Flow<String> = context.dataStore.data.map { it[KEY_EVENING_TIME] ?: "17:30" }
    val sleepTime: Flow<String> = context.dataStore.data.map { it[KEY_SLEEP_TIME] ?: "22:00" }

    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { it[KEY_DARK_MODE] = mode }
    }

    suspend fun setThemePalette(palette: String) {
        context.dataStore.edit { it[KEY_THEME_PALETTE] = palette }
    }

    suspend fun setGlowingEnabled(enabled: Boolean) {
        context.dataStore.edit { it[KEY_GLOWING_ENABLED] = enabled }
    }

    suspend fun setFontSizeScale(scale: Float) {
        context.dataStore.edit { it[KEY_FONT_SIZE_SCALE] = scale }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.dataStore.edit { it[KEY_VIBRATION_ENABLED] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[KEY_SOUND_ENABLED] = enabled }
    }

    suspend fun setNotificationSoundEnabled(enabled: Boolean) {
        SmartNotificationSoundEngine.setSoundEnabled(context, enabled)
        context.dataStore.edit { it[KEY_NOTIFICATION_SOUND_ENABLED] = enabled }
    }

    suspend fun setNotificationSoundMode(mode: SoundSelectionMode) {
        SmartNotificationSoundEngine.setSelectionMode(context, mode)
        context.dataStore.edit { it[KEY_NOTIFICATION_SOUND_MODE] = mode.id }
    }

    suspend fun setAvoidImmediateToneRepeat(avoid: Boolean) {
        SmartNotificationSoundEngine.setAvoidImmediateRepeat(context, avoid)
        context.dataStore.edit { it[KEY_AVOID_TONE_REPEAT] = avoid }
    }

    suspend fun setNotificationTone(tone: DhikrNotificationTone) {
        DhikrNotificationSoundCatalog.setSelectedTone(context, tone)
        context.dataStore.edit { it[KEY_NOTIFICATION_TONE] = tone.id }
    }

    suspend fun resetNotificationSoundDefaults() {
        SmartNotificationSoundEngine.resetToDefaults(context)
        context.dataStore.edit {
            it[KEY_NOTIFICATION_SOUND_ENABLED] = true
            it[KEY_NOTIFICATION_SOUND_MODE] = SoundSelectionMode.SMART_RANDOM.id
            it[KEY_AVOID_TONE_REPEAT] = true
            it[KEY_NOTIFICATION_TONE] = DhikrNotificationTone.DEFAULT.id
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[KEY_NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setReminderTimes(morning: String, evening: String, sleep: String) {
        context.dataStore.edit {
            it[KEY_MORNING_TIME] = morning
            it[KEY_EVENING_TIME] = evening
            it[KEY_SLEEP_TIME] = sleep
        }
    }
}
