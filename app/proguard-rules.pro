# Add project specific ProGuard rules here.
# Keep Room annotations & DB
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Keep Retrofit & Gson models
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keep class dev.imka.forumsaintek.data.model.** { *; }
-keep class dev.imka.forumsaintek.data.local.entity.** { *; }
-keep class dev.imka.forumsaintek.domain.model.** { *; }
-keep class dev.imka.forumsaintek.util.** { *; }

-keepattributes Signature
-keepattributes *Annotation*
