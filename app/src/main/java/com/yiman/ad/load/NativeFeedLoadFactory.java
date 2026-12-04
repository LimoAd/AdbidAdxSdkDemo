package com.yiman.ad.load;

import android.app.Activity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.yiman.ad.adbid.load.AdbidNativeFeedLoad;

/**
 * 信息流加载器工厂，返回 Adbid 链路实现。
 */
public final class NativeFeedLoadFactory {

    private NativeFeedLoadFactory() {
    }

    public static NativeFeedLoad create(@NonNull Activity activity, boolean selfRender,
                                        @Nullable String selfRenderUnitId,
                                        @NonNull NativeFeedLoad.Listener listener) {
        return new AdbidNativeFeedLoad(activity, selfRender, selfRenderUnitId, listener);
    }
}
