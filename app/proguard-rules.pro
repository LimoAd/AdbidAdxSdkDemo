# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# Glide 4.x

# demo 代码：com.yiman.ad 及其所有子包都不混淆
# 注意：com.yiman.ad.* 只匹配该包下的直接类，不含子包（如 com.yiman.ad.adbid），
# 会导致 AdbidAppConfigStore$RawApp 的字段名被改写，Gson 按字段名解析失败，
# 广告位 unitId 全部为空，正式包加载时报 "Ad unit id is empty or invalid"
-keep class com.yiman.ad.** { *; }

-keep public class * implements com.bumptech.glide.module.GlideModule
-keep class * extends com.bumptech.glide.module.AppGlideModule {
 <init>(...);
}
-keep public enum com.bumptech.glide.load.ImageHeaderParser$** {
  **[] $VALUES;
  public *;
}
-keep class com.bumptech.glide.load.data.ParcelableInputStream

-dontwarn com.bumptech.glide.load.resource.bitmap.VideoDecoder


#glide
-keep public class com.bumptech.glide.Glide {
    public static *** with(...);
}
-keep public class com.bumptech.glide.RequestManager {
    public *** asBitmap();
}
-keep public class com.bumptech.glide.RequestBuilder {
    public *** load(...);
    public *** listener(...);
    public *** into(android.widget.ImageView);
}
-keep public interface com.bumptech.glide.request.RequestListener { *; }

