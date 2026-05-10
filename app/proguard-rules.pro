# Add project specific ProGuard rules here.

# Gson
-keepattributes Signature
-keepattributes Exceptions
-keep class com.village.mgt2026.model.** { *; }
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer
