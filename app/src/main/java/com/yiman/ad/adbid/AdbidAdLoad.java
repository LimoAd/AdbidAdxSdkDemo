package com.yiman.ad.adbid;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.yiman.ad.utils.StringUtils;
import com.hy.richmob.lm.media.RichLMLossInfo;
import com.hy.richmob.lm.media.RichLMPlatform;
import com.hy.richmob.lm.media.RichLMAdInfo;
import com.hy.richmob.lm.media.RichLMBannerListener;
import com.hy.richmob.lm.media.RichLMError;
import com.hy.richmob.lm.media.RichLMListener;
import com.hy.richmob.lm.media.RichLMRewardListener;
import com.hy.richmob.lm.media.ad.RichLMAppOpen;
import com.hy.richmob.lm.media.ad.RichLMBannerView;
import com.hy.richmob.lm.media.ad.RichLMInterstitial;
import com.hy.richmob.lm.media.ad.RichLMRewarded;
import com.hy.richmob.lm.sdk.RichLMCustomController;
import com.hy.richmob.lm.sdk.RichLMInitConfig;
import com.hy.richmob.lm.sdk.RichLMLocation;
import com.hy.richmob.lm.sdk.RichLMSdk;
import com.hy.richmob.lm.sdk.RichLMSdkInitListener;
import com.hy.richmob.lm.utils.ViewUtils;
import com.yiman.ad.DemoRequestUtils;
import com.yiman.ad.IAdLoad;
import com.yiman.ad.MyApplication;
import com.yiman.ad.adbid.platform.PlatformManager;
import com.yiman.ad.load.NativeFeedLoad;
import com.yiman.ad.log.MainLogConsole;
import com.yiman.ad.log.ToastHub;
import com.yiman.ad.ui.NativeAdActivity;
import com.yiman.ad.ui.NativeAdCarouselActivity;
import com.yiman.ad.ui.NativeAdDrawActivity;
import com.yiman.ad.ui.NativeAdRecycleActivity;

import java.lang.ref.SoftReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdbidAdLoad extends IAdLoad {
    private static volatile AdbidAdLoad sInstance;

    @Nullable
    RichLMAppOpen appOpenAd;
    @Nullable
    RichLMRewarded rewardedAd;
    @Nullable
    RichLMInterstitial interstitialAd;
    private int size = 0;
    private SoftReference<ViewGroup> adContainer;
    private String token;
    private boolean autoShowReward;

    private AdbidAdLoad(Context context, MainLogConsole logConsole) {
        super(context, logConsole);
    }

    @NonNull
    public static AdbidAdLoad getInstance() {
        AdbidAdLoad instance = sInstance;
        if (instance == null) {
            throw new IllegalStateException("AdbidAdLoad not initialized, call getInstance(context, logConsole) first");
        }
        return instance;
    }

    @Nullable
    public static AdbidAdLoad getInstanceOrNull() {
        return sInstance;
    }

    @NonNull
    public static AdbidAdLoad getInstance(@NonNull Context context,
                                          @NonNull MainLogConsole logConsole) {
        if (sInstance == null) {
            synchronized (AdbidAdLoad.class) {
                if (sInstance == null) {
                    sInstance = new AdbidAdLoad(context, logConsole);
                }
            }
        } else {
            sInstance.update(context, logConsole);
        }
        return sInstance;
    }

    @Override
    public void init() {
        // Reserved for manual initialization logic.
        RichLMSdk.getInstance(MyApplication.myApplication).setDebugMode(true);
        //广告sdk初始化
        RichLMInitConfig config = RichLMInitConfig.builder(AdConfig.getSelectedAppId())
                //设置App渠道
                .setAppChannel("xiaomi")
                //设置App版本
                .setAppVersion("1.0.0")
                //设置用户ID
                .setUserId("xxxxxx")
                //设置隐私权限
                .addCustomController(new RichLMCustomController() {
                    //是否允许SDK主动使用手机硬件参数（如IMEI）
                    @Override
                    public boolean isCanUsePhoneState() {
                        return true;
                    }

                    //是否允许SDK使用个性化广告（GDPR/CCPA合规需关闭）
                    @Override
                    public boolean isSupportPersonalized() {
                        return false;
                    }

                    //是否允许SDK主动使用地理位置信息
                    @Override
                    public boolean isCanUseLocation() {
                        return true;
                    }

                    //是否允许SDK主动获取OAID
                    @Override
                    public boolean isCanUseWifiState() {
                        return true;
                    }

                    //是否允许SDK主动获取OAID
                    @Override
                    public boolean isCanUseOaid() {
                        return false;
                    }

                    //开发者可传入OAID（当isCanUseOaid=false时生效）
                    @Nullable
                    @Override
                    public String getDevOaid() {
                        return "f89b6f636f4ed58f";
                    }

                    //是否允许SDK获取应用安装列表
                    @Override
                    public boolean isCanUseAppList() {
                        return true;
                    }

                    //开发者可传入应用安装列表（当isCanUseAppList=false时生效）
                    @Nullable
                    @Override
                    public List<PackageInfo> getAppList() {
                        return Collections.emptyList();
                    }

                    //是否允许SDK获取ANDROID_ID
                    @Override
                    public boolean isCanUseAndroidId() {
                        return true;
                    }

                    // 开发者可传入ANDROID_ID（当isCanUseAndroidId=false时生效）
                    @Nullable
                    @Override
                    public String getAndroidId() {
                        return "";
                    }

                    //是否允许SDK获取MAC地址
                    @Override
                    public boolean isCanUseMacAddress() {
                        return true;
                    }

                    //开发者可传入MAC地址（当isCanUseMacAddress=false时生效）
                    @Nullable
                    @Override
                    public String getMacAddress() {
                        return "";
                    }

                    //是否允许写入存储卡权限
                    @Override
                    public boolean isCanUseWriteExternal() {
                        return true;
                    }

                    // 是否允许加载摇一摇广告（需加速度传感器权限）
                    @Override
                    public boolean isCanUseShakeAd() {
                        return true;
                    }

                    //是否允许SDK使用录音权限
                    @Override
                    public boolean isCanUseRecordAudio() {
                        return true;
                    }

                    //开发者可传入IMEI（当isCanUsePhoneState=false时生效）
                    @Nullable
                    @Override
                    public String getDevImei() {
                        return "";
                    }

                    //开发者可传入IMEI列表（多卡设备）
                    @Nullable
                    @Override
                    public String[] getDevImeiList() {
                        return new String[0];
                    }

                    //开发者可传入定位信息
                    @Nullable
                    @Override
                    public RichLMLocation getLocation() {
                        return null;
                    }

                    //是否允许SDK主动获取IP地址
                    @Override
                    public boolean isCanUseIP() {
                        return true;
                    }

                    //开发者可传入IP地址（当isCanUseIP=false时生效）
                    @Nullable
                    @Override
                    public String getIP() {
                        return "";
                    }
                }).build();
        RichLMSdk.getInstance(MyApplication.myApplication).initialize(config, new RichLMSdkInitListener() {
            @Override
            public void onSdkInitCallback(boolean isSuccess, RichLMError adbidError) {
                if (isSuccess) {
                    logSuccess("初始化成功");
                    toast("初始化成功");
                } else {
                    logError("初始化失败");
                    toast("初始化失败");
                }

            }
        });
    }

    public void checkS2SBiddingToken(String adUnitId, Runnable callback) {
        DemoRequestUtils.resolveBiddingToken(adUnitId, result -> {
            token = result;
            callback.run();
        });
    }

    @Override
    public void loadSplash() {
        checkS2SBiddingToken(AdConfig.getAdConfig().getSplashUnitId(), new Runnable() {
            @Override
            public void run() {
                RichLMListener appOpenAdListener = new RichLMListener() {
                    @Override
                    public void onAdLoad(@NonNull RichLMAdInfo adInfo) {
                        logSuccess("开屏广告加载成功，eCPM " + adInfo.getPrice());
                        toast("开屏广告加载成功");
                        if (appOpenAd != null) {
                            if (size % 2 > 0) appOpenAd.winNotice(1000);
                            else appOpenAd.lossNotice(
                                    new RichLMLossInfo(RichLMPlatform.GDT, 5000, "this is test " + "ad"));
                            size++;
                        }
                    }

                    @Override
                    public void onAdLoadFail(@Nullable String adUnitId, @NonNull RichLMError error) {
                        logError("开屏广告加载失败: " + error.getMessage());
                        toast("开屏广告加载失败");
                    }

                    @Override
                    public void onAdDisplayed(@NonNull RichLMAdInfo adInfo) {
                        logSuccess("开屏广告展示成功");
                        toast("开屏广告展示成功");
                    }

                    @Override
                    public void onAdDisplayedFailed(@NonNull RichLMAdInfo adInfo,
                                                    @NonNull RichLMError error) {
                        logError("开屏广告展示失败: " + error.getMessage());
                        toast("开屏广告展示失败");
                    }

                    @Override
                    public void onAdHidden(@NonNull RichLMAdInfo adInfo) {
                        if (adContainer.get() != null) adContainer.get().removeAllViews();
                        logInfo("开屏广告关闭");
                        toast("开屏广告关闭");
                        if (adContainer.get()!=null){
                            adContainer.get().setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onAdClicked(@NonNull RichLMAdInfo adInfo) {
                        logInfo("开屏广告被点击");
                        toast("开屏广告被点击");
                    }
                };
                if (appOpenAd != null) {
                    appOpenAd.destroy();
                }
                if (StringUtils.isEmpty(token)) {
                    appOpenAd = new RichLMAppOpen(AdConfig.getAdConfig().getSplashUnitId());
                } else {
                    appOpenAd = new RichLMAppOpen(AdConfig.getAdConfig().getSplashUnitId(), token);
                }
                appOpenAd.setAdListener(appOpenAdListener);
                appOpenAd.loadAd();
            }
        });
    }


    @Override
    public boolean isSplashReady() {
        return appOpenAd != null && appOpenAd.isReady();
    }

    @Override
    public void showSplash(@NonNull ViewGroup viewGroup) {
        adContainer = new SoftReference<>(viewGroup);
        if (isSplashReady()) {
            if (adContainer.get()!=null){
                adContainer.get().setVisibility(View.VISIBLE);
            }
            appOpenAd.showAd(viewGroup);
        }
    }

    @Override
    public void loadInterstitial() {
        checkS2SBiddingToken(AdConfig.getAdConfig().getInterUnitId(), () -> {
            RichLMListener interListener = new RichLMListener() {
                @Override
                public void onAdLoad(@NonNull RichLMAdInfo adInfo) {
                    logSuccess("插屏广告加载成功，eCPM " + adInfo.getPrice());
                    toast("插屏广告加载成功");
                    if (interstitialAd != null) {
                        if (size % 2 > 0) interstitialAd.winNotice(1000);
                        else interstitialAd.lossNotice(
                                new RichLMLossInfo(RichLMPlatform.GDT, 5000, "this is test " + "ad"));
                        size++;
                    }
                }

                @Override
                public void onAdLoadFail(@Nullable String adUnitId, @NonNull RichLMError error) {
                    logError("插屏广告加载失败: " + error.getMessage());
                    toast("插屏广告加载失败");
                }

                @Override
                public void onAdDisplayed(@NonNull RichLMAdInfo adInfo) {
                    logSuccess("插屏广告展示成功");
                    toast("插屏广告展示成功");
                }

                @Override
                public void onAdDisplayedFailed(@NonNull RichLMAdInfo adInfo,
                                                @NonNull RichLMError error) {
                    logError("插屏广告展示失败: " + error.getMessage());
                    toast("插屏广告展示失败");
                }

                @Override
                public void onAdHidden(@NonNull RichLMAdInfo adInfo) {
                    logInfo("插屏广告关闭");
                    toast("插屏广告关闭");
                }

                @Override
                public void onAdClicked(@NonNull RichLMAdInfo adInfo) {
                    logInfo("插屏广告被点击");
                    toast("插屏广告被点击");
                }
            };
            if (interstitialAd != null) {
                interstitialAd.destroy();
            }
            interstitialAd = new RichLMInterstitial(AdConfig.getAdConfig().getInterUnitId(), token);
            interstitialAd.setAdListener(interListener);
            interstitialAd.loadAd();
        });
    }

    @Override
    public boolean isInterstitialReady() {
        return interstitialAd != null && interstitialAd.isReady();
    }

    @Override
    public void showInterstitial() {
        if (isInterstitialReady()) {
            interstitialAd.showAd();
        }
    }

    @Override
    public void loadReward() {
        loadReward(false);
    }

    public void loadReward(boolean autoShow) {
        autoShowReward = autoShow;
        checkS2SBiddingToken(AdConfig.getAdConfig().getRewardUnitId(), () -> {
            RichLMRewardListener adbidRewardListener = new RichLMRewardListener() {
                @Override
                public void onUserReward(@NonNull RichLMAdInfo adInfo) {
                    logSuccess("激励广告发放奖励");
                    toast("激励广告发放奖励");

                }

                @Override
                public void onAdLoad(@NonNull RichLMAdInfo adInfo) {
                    logSuccess("激励广告加载成功，eCPM " + adInfo.getPrice());
                    toast("激励广告加载成功");
                    if (rewardedAd != null) {
                        if (autoShowReward) {
                            rewardedAd.winNotice(1000);
                            rewardedAd.showAd();
                        } else {
                            if (size % 2 > 0) rewardedAd.winNotice(1000);
                            else rewardedAd.lossNotice(
                                    new RichLMLossInfo(RichLMPlatform.GDT, 5000,
                                            "this is test " + "ad"));
                            size++;
                        }
                    }
                }

                @Override
                public void onAdLoadFail(@Nullable String adUnitId, @NonNull RichLMError error) {
                    logError("激励广告加载失败: " + error.getMessage());
                    toast("激励广告加载失败");
                }

                @Override
                public void onAdDisplayed(@NonNull RichLMAdInfo adInfo) {
                    logSuccess("激励广告展示成功");
                    toast("激励广告展示成功");
                }

                @Override
                public void onAdDisplayedFailed(@NonNull RichLMAdInfo adInfo,
                                                @NonNull RichLMError error) {
                    logError("激励广告展示失败: " + error.getMessage());
                    toast("激励广告展示失败");
                }

                @Override
                public void onAdHidden(@NonNull RichLMAdInfo adInfo) {
                    logInfo("激励广告关闭");
                    toast("激励广告关闭");
                }

                @Override
                public void onAdClicked(@NonNull RichLMAdInfo adInfo) {
                    logInfo("激励广告被点击");
                    toast("激励广告被点击");
                }
            };
            rewardedAd = new RichLMRewarded(AdConfig.getAdConfig().getRewardUnitId(), token);
            rewardedAd.setAdListener(adbidRewardListener);
            Map<String, Object> extra = new HashMap<>();
            extra.put("customId", "user_custom_id_12345");  // 用户自定义ID
            extra.put("testId", 189978878);
            extra.put("testUserName", "zhangSan");
            extra.put("testAdInfo", new ArrayList<>());
            rewardedAd.setLocalExtra(extra);
            rewardedAd.loadAd();
        });
    }

    @Override
    public boolean isRewardReady() {
        return rewardedAd != null && rewardedAd.isReady();
    }

    @Override
    public void showReward() {
        if (rewardedAd != null) rewardedAd.showAd();
    }

    @Override
    public void showBanner(@NonNull ViewGroup viewGroup) {
        checkS2SBiddingToken(AdConfig.getAdConfig().getBannerUnitId(), () -> {
            RichLMBannerView bannerView = new RichLMBannerView(context);
            bannerView.setUnitId(AdConfig.getAdConfig().getBannerUnitId());
            int width = context.getResources().getDisplayMetrics().widthPixels;//定一个宽度值，比如屏幕宽度
            int height = (int) (width / (320 / 50f));//按照比例转换高度的值
            bannerView.setAdSize(width, height);
            if (viewGroup instanceof FrameLayout) {
                FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, height);
                layoutParams.gravity = Gravity.CENTER;
                bannerView.setLayoutParams(layoutParams);
            } else {
                bannerView.setLayoutParams(
                        new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height));
            }
            bannerView.setBannerAdListener(new RichLMBannerListener() {
                @Override
                public void onBannerLoad(@NonNull RichLMAdInfo adInfo) {
                    logSuccess("横幅广告加载成功");
                    toast("横幅广告加载成功");
                    viewGroup.removeAllViews();
                    viewGroup.addView(bannerView);
                    if (size % 2 > 0) bannerView.winNotice(1000);
                    else bannerView.lossNotice(
                            new RichLMLossInfo(RichLMPlatform.GDT, 5000, "this is " + "test " + "ad"));
                    size++;
                }

                @Override
                public void onBannerFail(@Nullable String adUnitId, @NonNull RichLMError error) {
                    logError("横幅广告加载失败: " + error.getMessage());
                    toast("横幅广告加载失败");
                }

                @Override
                public void onBannerShow(@NonNull RichLMAdInfo adInfo) {
                    logSuccess("横幅广告展示成功，eCPM " + adInfo.getPrice());
                    toast("横幅广告展示成功");
                }

                @Override
                public void onBannerClose(@NonNull RichLMAdInfo adInfo) {
                    ViewUtils.removeFromParent(bannerView);
                    logInfo("横幅广告关闭");
                    toast("横幅广告关闭");
                }

                @Override
                public void onBannerClicked(@NonNull RichLMAdInfo adInfo) {
                    logInfo("横幅广告被点击");
                    toast("横幅广告被点击");
                }
            });

            bannerView.loadAd(token);
        });
    }

    @Override
    public void destroy() {
        if (appOpenAd != null) {
            appOpenAd.destroy();
            appOpenAd = null;
        }
        if (rewardedAd != null) {
            rewardedAd.destroy();
            rewardedAd = null;
        }

        if (interstitialAd != null) {
            interstitialAd.destroy();
            interstitialAd = null;
        }
    }

    @Override
    public void loadNative() {
        context.startActivity(nativeFeedIntent(NativeAdActivity.class, true));
    }

    @Override
    public void loadRecycleNative() {
        context.startActivity(nativeFeedIntent(NativeAdRecycleActivity.class, true));
    }

    @Override
    public void loadNativeDraw() {
        context.startActivity(nativeFeedIntent(NativeAdDrawActivity.class, true));
    }

    @Override
    public void loadNativeExpress() {
        context.startActivity(nativeFeedIntent(NativeAdActivity.class, false));
    }

    @Override
    public void loadRecycleNativeExpress() {
        context.startActivity(nativeFeedIntent(NativeAdRecycleActivity.class, false));
    }

    @Override
    public void loadNativeExpressDraw() {
        // Draw 仅保留自渲染入口，模版模式由首页隐藏该按钮
        context.startActivity(nativeFeedIntent(NativeAdDrawActivity.class, true));
    }

    @Override
    public void loadNativeExpressCarousel() {
        context.startActivity(nativeFeedIntent(NativeAdCarouselActivity.class, false));
    }

    private Intent nativeFeedIntent(Class<?> target, boolean selfRender) {
        return new Intent(context, target).putExtra(NativeFeedLoad.EXTRA_SELF_RENDER,
                selfRender);
    }

    private void logInfo(String msg) {
        logConsole.info(msg);
        Log.i("AdbidSdk", msg);
    }

    private void logSuccess(String msg) {
        logConsole.success(msg);
        Log.i("AdbidSdk", msg);
    }

    private void logError(String msg) {
        logConsole.error(msg);
        Log.e("AdbidSdk", msg);
    }

    private void toast(String msg) {
        ToastHub.show(context, msg);
    }
}
