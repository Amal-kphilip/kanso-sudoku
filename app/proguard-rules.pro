# Keep kotlinx.serialization generated serializers
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.atelier.sudoku.**$$serializer { *; }
-keepclassmembers class com.atelier.sudoku.** {
    *** Companion;
}
-keepclasseswithmembers class com.atelier.sudoku.** {
    kotlinx.serialization.KSerializer serializer(...);
}
