package com.yiman.ad;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.yiman.ad.adbid.AdConfig;
import com.yiman.ad.adbid.AdbidAdLoad;
import com.yiman.ad.adbid.AdbidAppSwitcher;
import com.yiman.ad.adbid.R;
import com.yiman.ad.adbid.platform.BottomSelectDialog;
import com.yiman.ad.adbid.platform.PlatformManager;
import com.yiman.ad.adbid.view.TitleBar;
import com.yiman.ad.load.NativeFeedLoad;
import com.yiman.ad.log.MainLogConsole;
import com.yiman.ad.log.ToastHub;
import com.yiman.ad.ui.NativeAdCarouselActivity;
import com.yiman.ad.utils.MMKVUtils;

public class MainActivity extends BaseActivity {

    private static final String KEY_S2S_ENABLED = "is_check_s2s";
    private MainPanelController panelController;

    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        TitleBar titleBar = findViewById(R.id.title_bar);
        if (titleBar != null) {
            titleBar.setTitle(R.string.app_name);
            titleBar.setListener(view -> finish());
        }

        panelController = new MainPanelController(this);
        panelController.bind();
        // 确保当前广告源单例已创建
        ensureAdLoadSingleton();

        bindAdSettings();
        initAdActions();
    }

    private void bindAdSettings() {
        TextView appButton = findViewById(R.id.btn_switch_app_id);
        appButton.setText(getString(R.string.app_switch_item_title, AdConfig.getSelectedAppKey()));
        appButton.setOnClickListener(view -> AdbidAppSwitcher.show(this,
                appKey -> appButton.setText(getString(R.string.app_switch_item_title, appKey))));

        TextView platformButton = findViewById(R.id.btn_change_platform);
        platformButton.setText(PlatformManager.getSummary());
        platformButton.setOnClickListener(view -> new BottomSelectDialog(this,
                () -> platformButton.setText(PlatformManager.getSummary())).show());

        Switch s2sSwitch = findViewById(R.id.btn_check_s2s);
        boolean enabled = MMKVUtils.getBoolean(KEY_S2S_ENABLED, false);
        s2sSwitch.setChecked(enabled);
        AdConfig.setS2SBiddingEnabled(enabled);
        s2sSwitch.setOnCheckedChangeListener((button, checked) -> {
            MMKVUtils.put(KEY_S2S_ENABLED, checked);
            AdConfig.setS2SBiddingEnabled(checked);
        });
    }

    private IAdLoad ensureAdLoadSingleton() {
        return panelController.getCurrentAdLoad();
    }

    /** 统一通过单例对象直接调用 */
    private IAdLoad adLoad() {
        return AdbidAdLoad.getInstance();
    }

    private MainLogConsole getLogConsole() {
        return panelController.getLogConsole();
    }

    @Override protected void onResume() {
        super.onResume();
        if (panelController != null) {
            panelController.rebindLogConsole();
            ensureAdLoadSingleton();
        }
    }

    private void initAdActions() {
        final Switch nativeTemplateSwitch = findViewById(R.id.btn_native_template_switch);
        final TextView nativeModeText = findViewById(R.id.text_native_mode);
        boolean nativeTemplateMode = MMKVUtils.getBoolean("is_native_template", false);
        nativeTemplateSwitch.setChecked(nativeTemplateMode);
        nativeModeText.setText(nativeTemplateMode
                ? R.string.app_native_mode_template : R.string.app_native_mode_self);
        updateDrawEntryVisibility(nativeTemplateMode);
        nativeTemplateSwitch.setOnCheckedChangeListener((button, checked) -> {
            MMKVUtils.put("is_native_template", checked);
            nativeModeText.setText(checked
                    ? R.string.app_native_mode_template : R.string.app_native_mode_self);
            updateDrawEntryVisibility(checked);
            getLogConsole().info("信息流模式切换为：" + (checked ? "模版" : "自渲染"));
        });

        findViewById(R.id.btn_ad_init_load).setOnClickListener(view -> {
            getLogConsole().info("广告初始化开始...");
            adLoad().init();
        });
        findViewById(R.id.btn_native_load).setOnClickListener(view -> {
            if (nativeTemplateSwitch.isChecked()) {
                getLogConsole().info("模版信息流开始加载单条...");
                adLoad().loadNativeExpress();
            } else {
                getLogConsole().info("信息流广告开始加载单条自渲染...");
                adLoad().loadNative();
            }
        });
        findViewById(R.id.btn_native_load_list).setOnClickListener(view -> {
            if (nativeTemplateSwitch.isChecked()) {
                getLogConsole().info("模版信息流开始加载列表...");
                adLoad().loadRecycleNativeExpress();
            } else {
                getLogConsole().info("信息流广告开始加载列表自渲染...");
                adLoad().loadRecycleNative();
            }
        });
        findViewById(R.id.btn_native_load_draw).setOnClickListener(view -> {
            if (nativeTemplateSwitch.isChecked()) {
                getLogConsole().info("模版信息流开始加载 Draw 页...");
                adLoad().loadNativeExpressDraw();
            } else {
                getLogConsole().info("信息流广告开始加载 Draw 自渲染...");
                adLoad().loadNativeDraw();
            }
        });
        findViewById(R.id.btn_native_load_carousel).setOnClickListener(view -> {
            boolean selfRender = !nativeTemplateSwitch.isChecked();
            getLogConsole().info("进入" + (selfRender ? "自渲染" : "模版") + "信息流轮播页...");
            startActivity(new Intent(this,
                    NativeAdCarouselActivity.class)
                    .putExtra(NativeFeedLoad.EXTRA_SELF_RENDER, selfRender));
        });

        findViewById(R.id.btn_banner_load).setOnClickListener(view -> {
            getLogConsole().info("横幅广告开始加载并展示...");
            adLoad().showBanner(findViewById(R.id.frame_ad_banner));
        });

        findViewById(R.id.btn_reward_Load).setOnClickListener(view -> {
            getLogConsole().info("激励广告开始加载...");
            adLoad().loadReward();
        });
        findViewById(R.id.btn_reward_ready).setOnClickListener(
                view -> showReadyToast("激励广告", adLoad().isRewardReady()));
        findViewById(R.id.btn_reward_show).setOnClickListener(view -> {
            getLogConsole().info("激励广告开始展示...");
            adLoad().showReward();
        });

        findViewById(R.id.btn_inter_load).setOnClickListener(view -> {
            getLogConsole().info("插屏广告开始加载...");
            adLoad().loadInterstitial();
        });
        findViewById(R.id.btn_inter_ready).setOnClickListener(
                view -> showReadyToast("插屏广告", adLoad().isInterstitialReady()));
        findViewById(R.id.btn_inter_show).setOnClickListener(view -> {
            getLogConsole().info("插屏广告开始展示...");
            adLoad().showInterstitial();
        });

        findViewById(R.id.btn_app_open_load).setOnClickListener(view -> {
            getLogConsole().info("开屏广告开始加载...");
            adLoad().loadSplash();
        });
        findViewById(R.id.btn_app_open_ready).setOnClickListener(
                view -> showReadyToast("开屏广告", adLoad().isSplashReady()));
        findViewById(R.id.btn_app_open_show).setOnClickListener(view -> {
            getLogConsole().info("开屏广告开始展示...");
            adLoad().showSplash(findViewById(R.id.frame_ad));
        });
    }

    private void updateDrawEntryVisibility(boolean templateMode) {
        View drawButton = findViewById(R.id.btn_native_load_draw);
        if (drawButton != null) {
            drawButton.setVisibility(templateMode ? View.GONE : View.VISIBLE);
        }
    }

    private void showReadyToast(String adName, boolean ready) {
        if (ready) {
            getLogConsole().success(adName + " isReady: true");
            ToastHub.show(this, adName + " 就绪 true");
        } else {
            getLogConsole().warning(adName + " isReady: false");
            ToastHub.show(this, adName + " 就绪 false");
        }
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        if (panelController != null) {
            panelController.unbind();
        }
        IAdLoad current = AdbidAdLoad.getInstanceOrNull();
        if (current != null) {
            current.destroy();
        }
    }
}
