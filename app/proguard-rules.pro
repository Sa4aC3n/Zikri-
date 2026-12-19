# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in the Android Gradle Plugin's proguard-android-optimize.txt file.
# You can edit the include path and order by changing the proguardFiles
# property in build.gradle.kts.

# Preserve SourceFile and LineNumberTable so Play Console mapping.txt can fully
# deobfuscate crash and ANR stack traces while keeping source file names generic.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve Kotlin enums used in Room entities, domain mapping, and DataStore preferences
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Defensive keep rules for Room database & entity models
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * {
    <fields>;
    <init>(...);
}

# Defensive keep rules for Moshi annotated models if referenced
-keepclassmembers class * {
    @com.squareup.moshi.Json <fields>;
}
-keep @com.squareup.moshi.JsonClass class * { *; }

# Keep Batoul Apps Adhan prayer calculation library classes
-keep class com.batoulapps.adhan.** { *; }

# Keep Tracker & Prayer BroadcastReceivers referenced by AndroidManifest
-keep class com.example.tracker.reminders.TrackerReminderReceiver { *; }
-keep class com.example.tracker.reminders.TrackerReminderBootReceiver { *; }
-keep class com.example.prayer.notifications.PrayerAlarmReceiver { *; }
-keep class com.example.prayer.notifications.PrayerAlarmBootReceiver { *; }
