# Hardened R8 Obfuscation & Reverse Engineering Defenses
-repackageclasses ''
-allowaccessmodification
-overloadaggressively
-useuniqueclassmembernames

# Strip logging calls from release binaries
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
    public static int e(...);
}

# Source code masking
-renamesourcefileattribute SourceFile
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod

# Kotlinx Serialization Rules
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
}
-keepclassmembers class * {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,allowobfuscation class * implements kotlinx.serialization.internal.GeneratedSerializer { *; }
-keepclassmembers class * implements kotlinx.serialization.KSerializer { <fields>; <methods>; }
-keepclasseswithmembers class * {
    @kotlinx.serialization.Serializable <init>(...);
}

# Ktor & OkHttp Engine Rules
-dontwarn io.ktor.**
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn kotlinx.coroutines.**

# Koin Dependency Injection
-dontwarn org.koin.**
-keep class org.koin.** { *; }

# Android Security & Credentials
-dontwarn androidx.credentials.**
-dontwarn androidx.security.crypto.**