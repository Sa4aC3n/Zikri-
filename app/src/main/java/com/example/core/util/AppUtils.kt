package com.example.core.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.CombinedVibration
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast
import com.example.domain.model.DhikrItem

object ShareHelper {

    fun formatForCopy(item: DhikrItem): String {
        return buildString {
            append("«${item.arabicText}»\n\n")
            if (item.sourceType.name == "QURAN") {
                append("📖 المصدر: ${item.sourceName} - ${item.quranSurah ?: ""} (الآية: ${item.quranVerse ?: ""})\n")
            } else {
                append("📖 المصدر: ${item.sourceName}")
                item.bookName?.let { append(" - $it") }
                item.chapterName?.let { append(" ($it)") }
                item.hadithNumber?.let { append(" - حديث رقم: $it") }
                append("\n")
                item.narrator?.let { append("👤 الراوي: $it\n") }
                append("🟢 درجة الحديث: ${item.authenticity.titleAr}\n")
            }
            item.benefit?.let { append("✨ الفضل: $it\n") }
            append("\n— عبر تطبيق «ذِكري | Zikri» للأذكار الموثقة")
        }
    }

    fun copyToClipboard(context: Context, item: DhikrItem) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val text = formatForCopy(item)
        val clip = ClipData.newPlainText("Dhikr", text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "تم نسخ الذكر والمصدر الموثق بنجاح", Toast.LENGTH_SHORT).show()
    }

    fun shareText(context: Context, item: DhikrItem) {
        val text = formatForCopy(item)
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "مشاركة الذكر الموثق")
        shareIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(shareIntent)
    }
}

object FeedbackHelper {

    fun triggerVibration(context: Context, isStrong: Boolean = false) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                val vibrator = vibratorManager?.defaultVibrator
                val effect = if (isStrong) {
                    VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK)
                } else {
                    VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK)
                }
                vibrator?.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (isStrong) {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(50)
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(15)
                }
            }
        } catch (e: Exception) {
            // Ignore if vibration permission or hardware unavailable
        }
    }
}
