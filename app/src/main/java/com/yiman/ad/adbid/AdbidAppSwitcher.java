package com.yiman.ad.adbid;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;

import androidx.annotation.NonNull;

import com.hy.richmob.lm.sdk.RichLMSdkConfiguration;
import com.yiman.ad.appswitch.AppSwitchDialog;
import com.yiman.ad.log.ToastHub;

import java.util.Collections;
import java.util.List;

/** Adbid：切换应用业务（共用 AppSwitchDialog 样式）。 */
public final class AdbidAppSwitcher {

    public interface OnSwitched {
        void onSwitched(@NonNull String appKey);
    }

    private AdbidAppSwitcher() {
    }

    public static void show(@NonNull Activity activity, @NonNull OnSwitched onSwitched) {
        List<String> ids = AdConfig.getAvailableAppIds();
        if (ids.isEmpty()) {
            ToastHub.show(activity, "当前模式无可用应用");
            return;
        }
        Collections.sort(ids);
        String current = AdConfig.getSelectedAppKey();

        new AppSwitchDialog(activity, ids, current, selectedAppId -> {
            if (selectedAppId.equals(current)) {
                return;
            }
            AdConfig.saveSelectedAppKey(selectedAppId);
            onSwitched.onSwitched(selectedAppId);

            if (RichLMSdkConfiguration.Instance.isInit()) {
                ToastHub.show(activity, "已切换 " + selectedAppId + "，请手动重启");
                restartApp();
            } else {
                ToastHub.show(activity, "已切换 " + selectedAppId + "，请重新初始化");
            }
        }).show();
    }

    private static void restartApp() {
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Process.killProcess(Process.myPid());
            System.exit(0);
        }, 500);
    }
}
