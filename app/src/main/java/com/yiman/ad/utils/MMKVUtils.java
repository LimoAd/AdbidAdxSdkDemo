package com.yiman.ad.utils;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.tencent.mmkv.MMKV;
import com.yiman.ad.MyApplication;

import java.util.Set;

/**
 * Demo 本地缓存工具，基于 MMKV。
 */
public final class MMKVUtils {

    private static final String MMKV_ID = "ad_bid_mmkv_config";

    private static volatile boolean initialized;
    private static MMKV sMmkv;

    private MMKVUtils() {
    }

    /** 在 Application.onCreate 中尽早调用。 */
    public static void init(@NonNull Context context) {
        if (initialized) {
            return;
        }
        synchronized (MMKVUtils.class) {
            if (initialized) {
                return;
            }
            MMKV.initialize(context.getApplicationContext());
            sMmkv = MMKV.mmkvWithID(MMKV_ID, MMKV.MULTI_PROCESS_MODE);
            initialized = true;
        }
    }

    @NonNull
    private static MMKV mmkv() {
        if (sMmkv == null) {
            Context context = MyApplication.myApplication;
            if (context == null) {
                throw new IllegalStateException("MMKVUtils not initialized: Application is null");
            }
            init(context);
        }
        return sMmkv;
    }

    public static void put(String key, Object value) {
        if (key == null || value == null) {
            return;
        }
        MMKV kv = mmkv();
        if (value instanceof Boolean) {
            kv.encode(key, (Boolean) value);
        } else if (value instanceof Float) {
            kv.encode(key, (Float) value);
        } else if (value instanceof Integer) {
            kv.encode(key, (Integer) value);
        } else if (value instanceof Long) {
            kv.encode(key, (Long) value);
        } else if (value instanceof Double) {
            kv.encode(key, (Double) value);
        } else if (value instanceof String) {
            kv.encode(key, (String) value);
        } else if (value instanceof byte[]) {
            kv.encode(key, (byte[]) value);
        } else if (value instanceof Set) {
            @SuppressWarnings("unchecked")
            Set<String> stringSet = (Set<String>) value;
            kv.encode(key, stringSet);
        }
    }

    public static boolean getBoolean(String key, boolean defValue) {
        return mmkv().decodeBool(key, defValue);
    }

    public static String getString(String key) {
        return getString(key, "");
    }

    @Nullable
    public static String getString(String key, String defValue) {
        return mmkv().decodeString(key, defValue);
    }

    public static int getInt(String key, int defValue) {
        return mmkv().decodeInt(key, defValue);
    }

    public static long getLong(String key, long defValue) {
        return mmkv().decodeLong(key, defValue);
    }

    public static float getFloat(String key, float defValue) {
        return mmkv().decodeFloat(key, defValue);
    }

    public static void remove(String key) {
        if (key == null) {
            return;
        }
        mmkv().removeValueForKey(key);
    }

    public static boolean contains(String key) {
        return key != null && mmkv().containsKey(key);
    }

    public static void clear() {
        mmkv().clearAll();
    }
}
