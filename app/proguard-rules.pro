# Keep kotlinx.serialization classes
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.hiddeck.app.model.**$$serializer { *; }
-keepclassmembers class com.hiddeck.app.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.hiddeck.app.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
