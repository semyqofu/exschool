# Keep Retrofit interfaces & annotations
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**

# Keep Gson DTOs and domain cache models
-keep class com.semyqofu.exschool.data.api.** { *; }
-keep class com.semyqofu.exschool.data.cache.** { *; }
-keep class com.semyqofu.exschool.domain.** { *; }
