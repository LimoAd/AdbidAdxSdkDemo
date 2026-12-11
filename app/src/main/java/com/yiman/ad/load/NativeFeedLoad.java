package com.yiman.ad.load;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.yfanads.ads.az.media.nativeAd.AdbidNativeAd;
import com.yfanads.ads.az.media.nativeExpress.AdbidNativeExpressAd;

/**
 * 信息流加载中立接口：页面只依赖该接口，通过 {@link NativeFeedLoadFactory}
 * 创建 Adbid 链路实现。
 */
public interface NativeFeedLoad {

    /** 页面启动时通过 Intent 传给页面的模式标记，true=自渲染，false=模版 */
    String EXTRA_SELF_RENDER = "extra_self_render";

    interface Listener {
        void onSelfRenderLoaded(@NonNull AdbidNativeAd ad);

        void onExpressLoaded(@NonNull AdbidNativeExpressAd ad);

        void onFailed(@NonNull String message);
    }

    /** 自渲染单次加载回调，供 Draw/列表等需要重复发起自渲染请求的场景使用。 */
    interface SelfRenderCallback {
        void onLoaded(@NonNull AdbidNativeAd ad);

        void onFailed(@NonNull String message);
    }

    boolean isSelfRender();

    boolean hasSlot();

    @NonNull
    String getMissingSlotTip();

    @Nullable
    String getUnitId();

    /** 按当前模式加载一次（自渲染或模版）。 */
    void load();

    boolean isAdReady();

    @Nullable
    AdbidNativeAd getNativeAd();

    @Nullable
    AdbidNativeExpressAd getExpressAd();

    /** 发起一次自渲染请求，可用于多次并发/顺序加载。 */
    void loadSelfRender(@NonNull SelfRenderCallback callback);

    void destroy();
}
