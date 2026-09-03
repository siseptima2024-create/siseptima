# Keep kotlinx.serialization models
-keepattributes *Annotation*, InnerClasses
-keep,includedescriptorclasses class com.siseptima.app.**$$serializer { *; }
-keepclassmembers class com.siseptima.app.** {
    *** Companion;
}
-keepclasseswithmembers class com.siseptima.app.** {
    kotlinx.serialization.KSerializer serializer(...);
}
