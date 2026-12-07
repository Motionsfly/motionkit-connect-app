# WebView JS interface (none used, but keep safe defaults)
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
-dontwarn com.google.zxing.**
