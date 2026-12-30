# Keep kotlinx.serialization serializers
-keepattributes *Annotation*, InnerClasses, SourceFile, LineNumberTable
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
-keepclassmembers enum com.koining.cardpocket.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep ITGSA SharedView Kit (reflection / vendor framework callbacks)
-keep class com.itgsa.animation.sharedview.** { *; }

# Keep ML Kit OCR & GMS vision components
-keep class com.google.mlkit.** { *; }
-dontwarn com.google.mlkit.**
-dontwarn com.google.android.gms.**

# Keep ZXing QR decoder
-keep class com.google.zxing.** { *; }
-dontwarn com.google.zxing.**

# Keep Biometric APIs
-keep class androidx.biometric.** { *; }

