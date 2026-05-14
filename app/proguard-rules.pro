# Add project specific ProGuard rules here.
# Keep Retrofit
-keep class com.raktavahini.model.** { *; }
-keep class com.raktavahini.api.** { *; }

# Keep Gson
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.google.gson.** { *; }

# Retrofit
-dontwarn retrofit2.**
-keep class retrofit2.** { *; }
-keepattributes Exceptions

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
