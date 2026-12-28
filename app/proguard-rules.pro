# Keep kotlinx.serialization serializers & @JavascriptInterface bridges
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.musemax.app.data.**$$serializer { *; }
-keepclassmembers class com.musemax.app.data.** {
    *** Companion;
}
-keepclasseswithmembers class com.musemax.app.data.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keepclassmembers class com.musemax.app.webview.MuseJsBridge {
    @android.webkit.JavascriptInterface <methods>;
}
