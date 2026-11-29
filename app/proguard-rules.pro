# Keep WebView @JavascriptInterface bridge methods intact under R8
-keepattributes JavascriptInterface
-keepattributes *Annotation*
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
-keep class com.ig.tv.webview.InstagramTvJsBridge {
    public *;
}
