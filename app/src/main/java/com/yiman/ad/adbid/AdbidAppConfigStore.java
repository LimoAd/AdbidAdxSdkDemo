package com.yiman.ad.adbid;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.yiman.ad.MyApplication;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 从 assets/adbid_apps.json 加载 Adbid demo 广告位配置。
 * 结构：appKey -> appId + 各广告位 unitId
 */
public final class AdbidAppConfigStore {

    private static final String TAG = "AdbidAppConfigStore";
    private static final String ASSET_FILE = "adbid_apps.json";
    private static final Gson GSON = new Gson();

    private static volatile boolean loaded;
    private static String defaultAppKey = "10005";
    private static final Map<String, AdConfig> appMap = new LinkedHashMap<>();

    private AdbidAppConfigStore() {
    }

    public static void ensureLoaded() {
        if (loaded) {
            return;
        }
        synchronized (AdbidAppConfigStore.class) {
            if (loaded) {
                return;
            }
            loadLocked();
        }
    }

    /** 每次启动强制从 assets 重新读取 JSON。 */
    public static void reload() {
        synchronized (AdbidAppConfigStore.class) {
            loaded = false;
            appMap.clear();
            defaultAppKey = "10005";
            loadLocked();
        }
    }

    private static void loadLocked() {
        Context context = MyApplication.myApplication;
        if (context == null) {
            Log.e(TAG, "Application is null, cannot load " + ASSET_FILE);
            loaded = true;
            return;
        }
        try (InputStream is = context.getAssets().open(ASSET_FILE);
             BufferedReader reader =
                     new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            parseRoot(sb.toString());
        } catch (Exception e) {
            Log.e(TAG, "load " + ASSET_FILE + " failed: " + e.getMessage(), e);
        }
        loaded = true;
    }

    private static void parseRoot(@NonNull String json) {
        JsonObject root = GSON.fromJson(json, JsonObject.class);
        if (root == null) {
            return;
        }
        if (root.has("defaultAppKey") && !root.get("defaultAppKey").isJsonNull()) {
            defaultAppKey = root.get("defaultAppKey").getAsString();
        }
        Type listType = TypeToken.getParameterized(List.class, RawApp.class).getType();
        List<RawApp> apps = GSON.fromJson(root.get("apps"), listType);
        if (apps == null) {
            return;
        }
        appMap.clear();
        for (RawApp raw : apps) {
            if (raw == null || TextUtils.isEmpty(raw.appKey)) {
                continue;
            }
            String appId = TextUtils.isEmpty(raw.appId) ? raw.appKey : raw.appId;
            AdConfig config = new AdConfig(
                    appId,
                    emptyToEmpty(raw.inter),
                    emptyToEmpty(raw.nativeDraw),
                    emptyToEmpty(raw.reward),
                    emptyToEmpty(raw.splash),
                    emptyToEmpty(raw.banner),
                    emptyToEmpty(raw.nativeBanner),
                    emptyToEmpty(raw.nativeExpress)
            );
            appMap.put(raw.appKey, config);
        }
    }

    @NonNull
    private static String emptyToEmpty(@Nullable String value) {
        return value == null ? "" : value;
    }

    @NonNull
    public static String getDefaultAppKey() {
        ensureLoaded();
        if (!TextUtils.isEmpty(defaultAppKey) && appMap.containsKey(defaultAppKey)) {
            return defaultAppKey;
        }
        if (!appMap.isEmpty()) {
            return appMap.keySet().iterator().next();
        }
        return "10005";
    }

    @NonNull
    public static List<String> getAvailableAppKeys() {
        ensureLoaded();
        return new ArrayList<>(appMap.keySet());
    }

    @Nullable
    public static AdConfig getApp(@Nullable String appKey) {
        ensureLoaded();
        if (TextUtils.isEmpty(appKey)) {
            return appMap.get(getDefaultAppKey());
        }
        AdConfig config = appMap.get(appKey);
        if (config != null) {
            return config;
        }
        return appMap.get(getDefaultAppKey());
    }

    public static boolean containsKey(@Nullable String appKey) {
        ensureLoaded();
        return !TextUtils.isEmpty(appKey) && appMap.containsKey(appKey);
    }

    /** Gson 原始结构 */
    @SuppressWarnings("unused")
    private static final class RawApp {
        String appKey;
        String appId;
        String splash;
        String inter;
        @com.google.gson.annotations.SerializedName("native_draw")
        String nativeDraw;
        @com.google.gson.annotations.SerializedName("native_banner")
        String nativeBanner;
        @com.google.gson.annotations.SerializedName("native_express")
        String nativeExpress;
        String banner;
        String reward;
    }
}
