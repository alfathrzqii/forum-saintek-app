# Add project specific ProGuard rules here.
# Keep Room annotations
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Keep Retrofit & Gson models
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keep class dev.imka.forumsaintek.data.model.** { *; }
-keep class dev.imka.forumsaintek.data.local.entity.** { *; }
-keepattributes Signature
-keepattributes *Annotation*
