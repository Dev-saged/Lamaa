# Keep Lamma domain, data, backup, and update serialization models intact in Release builds
-keep class com.lamma.app.domain.model.** { *; }
-keep class com.lamma.app.data.local.entity.** { *; }
-keep class com.lamma.app.data.backup.** { *; }
-keep class com.lamma.app.update.** { *; }

# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.lamma.app.**$$serializer { *; }
-keepclassmembers class com.lamma.app.** {
    *** Companion;
}
-keepclasseswithmembers class com.lamma.app.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**
