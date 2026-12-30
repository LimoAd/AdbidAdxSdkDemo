package com.yiman.ad.adbid.load;

import android.app.Activity;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.hy.richmob.lm.media.RichLMError;
import com.hy.richmob.lm.media.ad.RichLMNativeExpressLoader;
import com.hy.richmob.lm.media.ad.RichLMNativeLoader;
import com.hy.richmob.lm.media.nativeAd.RichLMNativeAd;
import com.hy.richmob.lm.media.nativeExpress.RichLMNativeExpressAd;
import com.hy.richmob.lm.media.nativeExpress.RichLMNativeExpressListener;
import com.hy.richmob.lm.media.nativeOverseas.RichLMNativeLoadListener;
import com.yiman.ad.DemoRequestUtils;
import com.yiman.ad.adbid.AdConfig;
import com.yiman.ad.load.NativeFeedLoad;

import java.util.ArrayList;
import java.util.List;

/**
 * 非 ADX（RichLMSdk 聚合）信息流实现：自渲染走 {@link RichLMNativeLoader}，
 * 模版走 {@link RichLMNativeExpressLoader}，与 ADX 链路完全隔离。
 */
public final class AdbidNativeFeedLoad implements NativeFeedLoad {

    private final Activity activity;
    private final boolean selfRender;
    private final Listener listener;
    @Nullable
    private final String selfRenderUnitId;
    @Nullable
    private final String expressUnitId;

    /** 支持多次自渲染请求（Draw / 列表场景），加载完成后自动移除 */
    private final List<RichLMNativeLoader> activeLoaders = new ArrayList<>();
    /**
     * 模版信息流每次请求使用独立 loader。已加载成功的 loader 持有广告的加载对象，
     * 不能再被下一次请求销毁，否则已展示在列表中的模版广告会变成空白只剩关闭按钮。
     */
    private final List<RichLMNativeExpressLoader> expressLoaders = new ArrayList<>();

    @Nullable
    private RichLMNativeAd nativeAd;
    @Nullable
    private RichLMNativeExpressAd expressAd;

    public AdbidNativeFeedLoad(@NonNull Activity activity, boolean selfRender,
                               @Nullable String selfRenderUnitId,
                               @NonNull Listener listener) {
        this.activity = activity;
        this.selfRender = selfRender;
        this.listener = listener;
        this.selfRenderUnitId = selfRender
                ? (TextUtils.isEmpty(selfRenderUnitId)
                ? AdConfig.getAdConfig().getNativeDrawUnitId() : selfRenderUnitId)
                : null;
        this.expressUnitId = selfRender ? null
                : AdConfig.getAdConfig().getNativeExpressUnitId();
    }

    @Override
    public boolean isSelfRender() {
        return selfRender;
    }

    @Override
    public boolean hasSlot() {
        return !TextUtils.isEmpty(selfRender ? selfRenderUnitId : expressUnitId);
    }

    @NonNull
    @Override
    public String getMissingSlotTip() {
        if (selfRender) {
            return "当前应用未配置自渲染信息流广告位";
        }
        return "当前应用未配置模版信息流广告位(native_express)";
    }

    @Nullable
    @Override
    public String getUnitId() {
        return selfRender ? selfRenderUnitId : expressUnitId;
    }

    @Override
    public void load() {
        if (!hasSlot()) {
            return;
        }
        if (!selfRender) {
            loadExpress(expressUnitId);
            return;
        }
        loadSelfRender(new SelfRenderCallback() {
            @Override
            public void onLoaded(@NonNull RichLMNativeAd ad) {
                nativeAd = ad;
                listener.onSelfRenderLoaded(ad);
            }

            @Override
            public void onFailed(@NonNull String message) {
                listener.onFailed(message);
            }
        });
    }

    @Override
    public void loadSelfRender(@NonNull SelfRenderCallback callback) {
        if (TextUtils.isEmpty(selfRenderUnitId)) {
            callback.onFailed(getMissingSlotTip());
            return;
        }
        final RichLMNativeLoader[] ref = new RichLMNativeLoader[1];
        RichLMNativeLoader loader = new RichLMNativeLoader(activity, selfRenderUnitId,
                new RichLMNativeLoadListener() {
                    @Override
                    public void onNativeAdLoaded(@NonNull RichLMNativeAd ad) {
                        activeLoaders.remove(ref[0]);
                        callback.onLoaded(ad);
                    }

                    @Override
                    public void onNativeAdLoadFail(@NonNull RichLMError adError) {
                        activeLoaders.remove(ref[0]);
                        callback.onFailed(adError.getMessage());
                    }
                });
        ref[0] = loader;
        activeLoaders.add(loader);
        DemoRequestUtils.resolveBiddingToken(selfRenderUnitId, token -> {
            if (activity.isFinishing() || !activeLoaders.contains(ref[0])) {
                return;
            }
            ref[0].loadAd(token);
        });
    }

    private void loadExpress(@NonNull String adUnitId) {
        final RichLMNativeExpressLoader loader = new RichLMNativeExpressLoader(activity, adUnitId, null);
        loader.setAdListener(new RichLMNativeExpressListener() {
            @Override
            public void onNativeExpressAdLoaded(@NonNull RichLMNativeExpressAd ad) {
                // 保留 loader，页面销毁时再统一释放；已展示广告的渲染 View 依赖它存活
                expressAd = ad;
                listener.onExpressLoaded(ad);
            }

            @Override
            public void onNativeExpressAdLoadFail(@NonNull RichLMError adError) {
                expressLoaders.remove(loader);
                listener.onFailed(adError.getMessage());
            }
        });
        expressLoaders.add(loader);
        DemoRequestUtils.resolveBiddingToken(adUnitId, token -> {
            if (activity.isFinishing() || !expressLoaders.contains(loader)) {
                return;
            }
            loader.loadAd(token);
        });
    }

    @Override
    public boolean isAdReady() {
        if (selfRender) {
            return nativeAd != null && nativeAd.isReady();
        }
        return expressAd != null && expressAd.isReady();
    }

    @Nullable
    @Override
    public RichLMNativeAd getNativeAd() {
        return nativeAd;
    }

    @Nullable
    @Override
    public RichLMNativeExpressAd getExpressAd() {
        return expressAd;
    }

    @Override
    public void destroy() {
        nativeAd = null;
        for (RichLMNativeLoader loader : activeLoaders) {
            loader.setAdListener(null);
        }
        activeLoaders.clear();
        expressAd = null;
        for (RichLMNativeExpressLoader loader : expressLoaders) {
            loader.destroy();
        }
        expressLoaders.clear();
    }
}
