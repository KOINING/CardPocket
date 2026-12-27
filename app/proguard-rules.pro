# Keep kotlinx.serialization serializers
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.koining.cardpocket.data.**$$serializer { *; }
-keepclassmembers class com.koining.cardpocket.data.** {
    *** Companion;
}
-keepclasseswithmembers class com.koining.cardpocket.data.** {
    kotlinx.serialization.KSerializer serializer(...);
}
