# R8 Full-Mode ProGuard configuration for Zikri (Offline-First Release Optimization)
# Appended to AGP's proguard-android-optimize.txt.

# Preserve stack trace line numbers for Google Play Console mapping.txt deobfuscation
# while hiding internal source filenames.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Flatten obfuscated internal classes into a single short package to shrink DEX strings
# and maximize safe obfuscation coverage.
-repackageclasses 'z'

# Allow package-private & protected access widening during R8 optimization.
-allowaccessmodification

# Strip verbose/debug/info logs from release builds (keep Log.w / Log.e).
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}

# Preserve enum valueOf/values used by Room string mapping & DataStore preferences.
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Note: MainActivity, ZikriApplication, BroadcastReceivers, and RoomDatabase implementations
# are automatically kept by AAPT2 manifest rules and Room's bundled consumer ProGuard rules.
