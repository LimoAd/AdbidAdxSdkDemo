package com.yiman.ad.adbid;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.yiman.ad.IAdLoad;
import com.yiman.ad.log.MainLogConsole;
import com.yiman.ad.utils.MMKVUtils;

import java.util.List;

/**
 * Adbid demo 配置入口：从 assets/adbid_apps.json 读取应用与广告位。
 */
@SuppressWarnings("unused")
public class AdConfig {
    private String appId;
    private final String interUnitId;
    private final String nativeDrawUnitId;
    private final String rewardUnitId;
    private final String splashUnitId;
    private final String bannerUnitId;
    private final String nativeBannerUnitId;
    private final String nativeExpressUnitId;

    private static final String KEY_APP_ID = "app_id_adbid";

    private static boolean s2sBiddingEnabled = false;

    public static boolean isS2SBiddingEnabled() {
        return s2sBiddingEnabled;
    }

    public static void setS2SBiddingEnabled(boolean enabled) {
        s2sBiddingEnabled = enabled;
    }

    public static IAdLoad getAdLoad(@NonNull Context context, @NonNull MainLogConsole logConsole) {
        return AdbidAdLoad.getInstance(context, logConsole);
    }

    @NonNull
    public static String resolveSelectionKey(String appId) {
        AdbidAppConfigStore.ensureLoaded();
        if (appId != null && AdbidAppConfigStore.containsKey(appId)) {
            return appId;
        }
        return AdbidAppConfigStore.getDefaultAppKey();
    }

    @Nullable
    public String getNativeBannerUnitId() {
        return nativeBannerUnitId;
    }

    @Nullable
    public String getNativeExpressUnitId() {
        return nativeExpressUnitId;
    }

    @NonNull
    public static String resolveAppId(String appId) {
        AdConfig config = AdbidAppConfigStore.getApp(resolveSelectionKey(appId));
        return config != null ? config.appId : AdbidAppConfigStore.getDefaultAppKey();
    }

    @NonNull
    public static List<String> getAvailableAppIds() {
        return AdbidAppConfigStore.getAvailableAppKeys();
    }

    @NonNull
    public static String getSelectedAppKey() {
        String cached = MMKVUtils.getString(KEY_APP_ID, "");
        String resolved = resolveSelectionKey(cached);
        // 缓存应用不在 JSON 中时，回写默认应用
        if (cached == null || !cached.equals(resolved)) {
            MMKVUtils.put(KEY_APP_ID, resolved);
        }
        return resolved;
    }

    @NonNull
    public static String getSelectedAppId() {
        return resolveAppId(getSelectedAppKey());
    }

    public static void saveSelectedAppKey(@NonNull String appKey) {
        MMKVUtils.put(KEY_APP_ID, resolveSelectionKey(appKey));
    }

    /** 启动时：重新读 JSON，校正应用缓存。 */
    @NonNull
    public static String syncOnStartup() {
        AdbidAppConfigStore.reload();
        return getSelectedAppKey();
    }

    @NonNull
    public static AdConfig getAdConfig() {
        AdConfig config = AdbidAppConfigStore.getApp(getSelectedAppKey());
        if (config != null) {
            return config;
        }
        return new AdConfig(AdbidAppConfigStore.getDefaultAppKey(), "", "", "", "", "");
    }

    public AdConfig(String appId, String interUnitId, String nativeDrawUnitId, String rewardUnitId,
                    String splashUnitId, String bannerUnitId) {
        this(appId, interUnitId, nativeDrawUnitId, rewardUnitId, splashUnitId, bannerUnitId, "");
    }

    public AdConfig(String appId, String interUnitId, String nativeDrawUnitId, String rewardUnitId,
                    String splashUnitId, String bannerUnitId, String nativeBannerUnitId) {
        this(appId, interUnitId, nativeDrawUnitId, rewardUnitId, splashUnitId, bannerUnitId,
                nativeBannerUnitId, "");
    }

    public AdConfig(String appId, String interUnitId, String nativeDrawUnitId, String rewardUnitId,
                    String splashUnitId, String bannerUnitId, String nativeBannerUnitId,
                    String nativeExpressUnitId) {
        this.appId = appId;
        this.interUnitId = interUnitId;
        this.nativeDrawUnitId = nativeDrawUnitId;
        this.nativeBannerUnitId = nativeBannerUnitId;
        this.nativeExpressUnitId = nativeExpressUnitId;
        this.rewardUnitId = rewardUnitId;
        this.splashUnitId = splashUnitId;
        this.bannerUnitId = bannerUnitId;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getInterUnitId() {
        return interUnitId;
    }

    public String getNativeDrawUnitId() {
        return nativeDrawUnitId;
    }

    public String getRewardUnitId() {
        return rewardUnitId;
    }

    public String getSplashUnitId() {
        return splashUnitId;
    }

    public String getBannerUnitId() {
        return bannerUnitId;
    }

    @NonNull
    @Override
    public String toString() {
        return "AdConfig{" + "appId='" + appId + '\'' + ", interUnitId='" + interUnitId + '\'' +
                ", nativeDrawUnitId='" + nativeDrawUnitId + '\'' +
                ", nativeBannerUnitId='" + nativeBannerUnitId + '\'' +
                ", rewardUnitId='" + rewardUnitId + '\'' + ", splashUnitId='" + splashUnitId +
                '\'' + ", bannerUnitId='" + bannerUnitId + '\'' + '}';
    }
}
