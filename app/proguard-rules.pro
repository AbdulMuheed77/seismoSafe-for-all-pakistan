# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# ── Keep annotations and signatures for reflection-based libraries ──────────
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes InnerClasses,EnclosingMethod

# ── OkHttp ───────────────────────────────────────────────────────────────────
-dontwarn okhttp3.**
-dontwarn okio.**
-keep class okhttp3.** { *; }
-keep interface okhttp3.** { *; }
-keepclassmembers class okhttp3.** { *; }

# ── Moshi (JSON serialization) ───────────────────────────────────────────────
-keep class com.squareup.moshi.** { *; }
-keep @com.squareup.moshi.JsonQualifier @interface *
-keepclassmembers @com.squareup.moshi.JsonClass class * {
    <init>(...);
}
-keep class **JsonAdapter {
    <init>(...);
}
-keepclassmembers class **JsonAdapter {
    <init>(...);
}
# Keep Moshi-generated adapters for our data classes
-keep class com.example.data.** { *; }

# ── Retrofit ─────────────────────────────────────────────────────────────────
-dontwarn retrofit2.**
-keep class retrofit2.** { *; }
-keepattributes Signature
-keepattributes Exceptions

# ── Kotlin Coroutines ────────────────────────────────────────────────────────
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-dontwarn kotlinx.coroutines.**

# ── Room Database ────────────────────────────────────────────────────────────
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }
-keepclassmembers class * {
    @androidx.room.* <methods>;
}
-dontwarn androidx.room.paging.**

# ── Coil (image loading) ─────────────────────────────────────────────────────
-dontwarn coil.**
-keep class coil.** { *; }

# ── Google Play Services Location ───────────────────────────────────────────
-keep class com.google.android.gms.location.** { *; }
-keep class com.google.android.gms.common.** { *; }
-dontwarn com.google.android.gms.**

# ── SeismoSafe app data models (used by Moshi + Room) ───────────────────────
-keep class com.example.data.SurveyEntity { *; }
-keep class com.example.data.SupabaseClient { *; }
-keep class com.example.data.SupabaseClient$* { *; }
-keep class com.example.data.RvsEngine { *; }
-keep class com.example.data.RvsScoringConfig { *; }
-keep class com.example.data.RvsScoringConfig$* { *; }
-keep class com.example.data.AppDatabase { *; }
-keep class com.example.data.SurveyDao { *; }
-keep class com.example.data.SurveyRepository { *; }

# ── ViewModel (accessed via reflection by Compose) ──────────────────────────
-keep class com.example.ui.SeismoViewModel { *; }

# ── Jetpack Compose ─────────────────────────────────────────────────────────
-dontwarn androidx.compose.**
-keep class androidx.compose.** { *; }

# ── AndroidX general ────────────────────────────────────────────────────────
-dontwarn androidx.**
-keep class androidx.** { *; }

# ── Kotlin stdlib ───────────────────────────────────────────────────────────
-dontwarn kotlin.**
-keep class kotlin.Metadata { *; }

