# ProGuard / R8 Rules for PawsInn POS Final Release
-keepattributes *Annotation*
-keepattributes Signature, InnerClasses, EnclosingMethod

# Keep Data Models, Room Database Entities & DAOs
-keep class com.ute.pawsin.model.** { *; }
-keep class com.ute.pawsin.database.** { *; }
-keep class com.ute.pawsin.domain.** { *; }
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Keep ViewBinding generated classes
-keepclassmembers class * implements androidx.viewbinding.ViewBinding {
    public static *** inflate(...);
    public static *** bind(...);
}
