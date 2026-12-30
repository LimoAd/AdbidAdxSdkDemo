package com.yiman.ad.ui;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.hy.richmob.lm.media.AdMaterialType;
import com.hy.richmob.lm.media.RichLMAdInfo;
import com.hy.richmob.lm.media.RichLMError;
import com.hy.richmob.lm.media.nativeAd.RichLMAppDownLoadListener;
import com.hy.richmob.lm.media.nativeAd.RichLMNativeAd;
import com.hy.richmob.lm.media.nativeAd.RichLMNativeAdView;
import com.hy.richmob.lm.media.nativeAd.RichLMNativeEventListener;
import com.hy.richmob.lm.media.nativeAd.RichLMNativeVideoListener;
import com.hy.richmob.lm.media.nativeExpress.RichLMNativeExpressAd;
import com.yiman.ad.DemoRequestUtils;
import com.yiman.ad.adbid.AdConfig;
import com.yiman.ad.BaseActivity;
import com.yiman.ad.adbid.R;
import com.yiman.ad.adbid.utils.BindViewUtils;
import com.yiman.ad.adbid.view.TitleBar;
import com.yiman.ad.load.NativeFeedLoad;
import com.yiman.ad.load.NativeFeedLoadFactory;
import com.yiman.ad.log.MainLogConsole;

import java.util.ArrayList;
import java.util.List;

public class NativeAdActivity extends BaseActivity implements View.OnClickListener {
    private static final class PlacementOption {
        final String label;
        final String placementId;

        PlacementOption(String label, String placementId) {
            this.label = label;
            this.placementId = placementId;
        }
    }

    private final MainLogConsole logConsole = new MainLogConsole();
    private final List<PlacementOption> availablePlacementOptions = new ArrayList<>();
    private PlacementOption drawPlacementOption;
    private PlacementOption bottomPlacementOption;
    private NativeFeedLoad mFeedLoader;
    private boolean selfRender;
    private RichLMNativeAd mNativeAd;
    private RichLMNativeExpressAd mExpressAd;

    private RichLMNativeAdView mATNativeView;
    private TextView mTVLoadAdBtn;
    private TextView mTVIsAdReadyBtn;
    private TextView mTVShowAdBtn;
    private View mLayoutAdSettingCard;
    private View mLayoutAdSlotTabs;
    private TextView mTVDrawTab;
    private TextView mTVBottomTab;
    private View mPanel;
    private View videoControl;
    private View videoStart;
    private View videoPause;
    private Button videoMuteChange;
    private String currentPlacementLabel;
    private String currentPlacementId;
    //是否自定义video展示
    private boolean isCustomVideo = false;

    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_native);
        selfRender = getIntent().getBooleanExtra(NativeFeedLoad.EXTRA_SELF_RENDER, true);
        initPlacementOptions();
        initView();
        initListener();
        initFeedLoader();
        updatePlacementUI();
        if (!hasSlot()) {
            logConsole.warning("[" + currentPlacementForLog() + "] " + missingSlotTip());
        }
    }


    protected void initView() {
        mTVLoadAdBtn = findViewById(R.id.load_ad_btn);
        mTVIsAdReadyBtn = findViewById(R.id.is_ad_ready_btn);
        mTVShowAdBtn = findViewById(R.id.show_ad_btn);
        mLayoutAdSettingCard = findViewById(R.id.layout_ad_setting_card);
        mLayoutAdSlotTabs = findViewById(R.id.layout_ad_slot_tabs);
        mTVDrawTab = findViewById(R.id.tab_draw);
        mTVBottomTab = findViewById(R.id.tab_bottom);
        TitleBar titleBar = findViewById(R.id.title_bar);
        titleBar.setTitle(selfRender ? R.string.app_section_native
                : R.string.app_section_native_express_sdk);
        titleBar.setListener(view -> finish());

        //广告布局
        mPanel = findViewById(R.id.rl_panel);
        if (selfRender) {
            recreateNativeAdView();
        }


        //视频广告操作布局
        videoControl = findViewById(R.id.layout_video_control);
        videoPause = findViewById(R.id.btn_pause);
        videoStart = findViewById(R.id.btn_start);
        videoMuteChange = findViewById(R.id.btn_mute);
        ScrollView logScroll = findViewById(R.id.scroll_log);
        TextView logText = findViewById(R.id.text_log);
        logConsole.bind(logScroll, logText);
        logConsole.clear();
        logConsole.info((selfRender ? "自渲染" : "模版") + "信息流页面已打开，当前广告位: "
                + currentPlacementForLog());

    }

    protected void initListener() {
        mTVLoadAdBtn.setOnClickListener(this);
        mTVIsAdReadyBtn.setOnClickListener(this);
        mTVShowAdBtn.setOnClickListener(this);
        mTVDrawTab.setOnClickListener(this);
        mTVBottomTab.setOnClickListener(this);
    }

    private void initFeedLoader() {
        releaseFeedLoader();
        mFeedLoader = NativeFeedLoadFactory.create(this, selfRender, currentPlacementId,
                new NativeFeedLoad.Listener() {
            @Override public void onSelfRenderLoaded(@NonNull RichLMNativeAd nativeAd) {
                RichLMAdInfo adInfo = nativeAd.getAdbidAdInfo();
                String msg = "load success ecpm " + (adInfo == null ? "adinfo null" :
                        adInfo.getPrice());
                showToast(msg);
                logConsole.success("[" + currentPlacementForLog() + "] 信息流加载成功: " + msg);
            }

            @Override public void onExpressLoaded(@NonNull RichLMNativeExpressAd ad) {
                RichLMAdInfo adInfo = ad.getAdbidAdInfo();
                String msg = "load success ecpm " + (adInfo == null ? "adinfo null" :
                        adInfo.getPrice());
                showToast(msg);
                logConsole.success("[" + currentPlacementForLog() + "] 模版信息流加载成功: " + msg);
            }

            @Override public void onFailed(@NonNull String message) {
                showToast("load fail");
                logConsole.error("[" + currentPlacementForLog() + "] 信息流加载失败: " + message);
            }
        });
    }

    private void loadAd() {
        if (!hasSlot() || mFeedLoader == null) {
            showToast(getString(R.string.app_native_slot_none));
            logConsole.warning("[" + currentPlacementForLog() + "] 当前无可用广告位，无法加载信息流广告");
            return;
        }
        destroyAd();
        if (selfRender) {
            recreateNativeAdView();
        } else {
            recreateExpressAdView();
        }
        resetPreviewState();
        logConsole.info("开始加载" + (selfRender ? "自渲染" : "模版") + "信息流，广告位: "
                + currentPlacementLabel
                + (AdConfig.isS2SBiddingEnabled() && selfRender ? " (S2SBidding)" : ""));
        mFeedLoader.load();
    }

    private boolean isAdReady() {
        if (!hasSlot() || mFeedLoader == null) {
            showToast(getString(R.string.app_native_slot_none));
            logConsole.warning("[" + currentPlacementForLog() + "] 当前无可用广告位，无法检查信息流就绪状态");
            return false;
        }
        boolean isReady = mFeedLoader.isAdReady();
        showToast("load isReady " + isReady);
        if (isReady) {
            logConsole.success("[" + currentPlacementForLog() + "] "
                    + (selfRender ? "自渲染" : "模版") + "信息流就绪: true");
        } else {
            logConsole.warning("[" + currentPlacementForLog() + "] "
                    + (selfRender ? "自渲染" : "模版") + "信息流就绪: false");
        }
        return isReady;
    }

    private void showAd() {
        if (!hasSlot() || mFeedLoader == null) {
            showToast(getString(R.string.app_native_slot_none));
            logConsole.warning("[" + currentPlacementForLog() + "] 当前无可用广告位，无法展示信息流广告");
            return;
        }
        if (!selfRender) {
            showExpressAd();
            return;
        }
        RichLMNativeAd nativeAd = mFeedLoader.getNativeAd();
        if (nativeAd != null) {
            logConsole.info("[" + currentPlacementForLog() + "] 开始展示自渲染信息流");
            if (mNativeAd != null) {
                mNativeAd.destroy();
            }
            mNativeAd = nativeAd;
            //设置事件监听
            mNativeAd.setEventListener(new RichLMNativeEventListener() {
                @Override public void onImpression(@NonNull RichLMNativeAdView view,
                                                   @NonNull RichLMAdInfo adInfo) {
                    videoControl.setVisibility(
                            nativeAd.getAdMaterialType() == AdMaterialType.VIDEO ? View.VISIBLE :
                                    View.INVISIBLE);
                    showToast("ad impress");
                    logConsole.success("[" + currentPlacementForLog() + "] 信息流曝光成功");
                }

                @Override public void onNativeAdClick(@NonNull RichLMNativeAdView view,
                                                      @NonNull RichLMAdInfo adInfo) {
                    showToast("ad click");
                    logConsole.info("[" + currentPlacementForLog() + "] 信息流被点击");
                }

                @Override public void onAdClose(@Nullable RichLMNativeAdView view) {
                    showToast("ad close");
                    logConsole.warning("[" + currentPlacementForLog() + "] 信息流已关闭");
                }
            });

            mNativeAd.setDislikeCallbackListener(info -> {
                showToast("dislike click");
                logConsole.warning("[" + currentPlacementForLog() + "] 触发不感兴趣回调");
            });

            if (!isCustomVideo) {
                BindViewUtils.registerView(this, mNativeAd, mATNativeView);
            }/*else {
                BindViewUtils.registerCustomViewView(this, mNativeAd, mATNativeView);
            }*/
            initAdNativeListener(mNativeAd);

            mATNativeView.setVisibility(View.VISIBLE);
            mPanel.setVisibility(View.VISIBLE);
            logConsole.success("[" + currentPlacementForLog() + "] 广告视图已绑定到预览区");
        } else {
            logConsole.warning("[" + currentPlacementForLog() + "] 当前无可展示的信息流广告，请先加载");
        }


    }

    private void showExpressAd() {
        RichLMNativeExpressAd ad = mFeedLoader.getExpressAd();
        if (ad == null) {
            logConsole.warning("[" + currentPlacementForLog() + "] 当前无可展示的模版信息流广告，请先加载");
            return;
        }
        if (mExpressAd != null && mExpressAd != ad) {
            mExpressAd.destroy();
        }
        mExpressAd = ad;
        ad.setEventListener(new RichLMNativeEventListener() {
            @Override public void onImpression(@NonNull RichLMNativeAdView view,
                                               @NonNull RichLMAdInfo adInfo) {
                videoControl.setVisibility(View.INVISIBLE);
                showToast("ad impress");
                logConsole.success("[" + currentPlacementForLog() + "] 模版信息流曝光成功");
            }

            @Override public void onNativeAdClick(@NonNull RichLMNativeAdView view,
                                                  @NonNull RichLMAdInfo adInfo) {
                showToast("ad click");
                logConsole.info("[" + currentPlacementForLog() + "] 模版信息流被点击");
            }

            @Override public void onAdClose(@Nullable RichLMNativeAdView view) {
                showToast("ad close");
                logConsole.warning("[" + currentPlacementForLog() + "] 模版信息流已关闭");
                resetPreviewState();
            }
        });
        ad.setVideoListener(new RichLMNativeVideoListener() {
            @Override public void onVideoStart() {
                logText("video status: start");
            }

            @Override public void onVideoPause() {
                logText("video status: pause");
            }

            @Override public void onVideoResume() {
                logText("video status: resume");
            }

            @Override public void onVideoComplete() {
                logText("video status: end");
            }

            @Override public void onVideoError(RichLMError error) {
                logText("video status: error " + error.getMessage());
            }

            @Override public void onVideoProgressUpdate(long current, long duration) {
                if (duration <= 0) {
                    return;
                }
                int progress = (int) (current * 100F / duration);
                logText("video progress：" + progress + "%");
            }
        });
        mATNativeView.setVisibility(View.VISIBLE);
        mPanel.setVisibility(View.VISIBLE);
        ad.registerViews(mATNativeView);
        logConsole.success("[" + currentPlacementForLog() + "] 模版广告视图已绑定到预览区");
    }

    /** 模版信息流预览容器：RichLMNativeAdView 铺满预览区，不再复用以自渲染布局。 */
    private void recreateExpressAdView() {
        if (!(mPanel instanceof ViewGroup)) {
            return;
        }
        ViewGroup panelGroup = (ViewGroup) mPanel;
        panelGroup.removeAllViews();
        FrameLayout wrapper = new FrameLayout(this);
        wrapper.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        RichLMNativeAdView nativeAdView = new RichLMNativeAdView(this);
        nativeAdView.setId(R.id.native_ad_view);
        nativeAdView.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT));
        nativeAdView.setBackgroundResource(android.R.color.transparent);
        wrapper.addView(nativeAdView);
        panelGroup.addView(wrapper);
        mATNativeView = nativeAdView;
    }

    private void initPlacementOptions() {
        availablePlacementOptions.clear();
        AdConfig adConfig = AdConfig.getAdConfig();
        drawPlacementOption = createPlacementOption(getString(R.string.app_native_slot_draw),
                adConfig.getNativeDrawUnitId());
        bottomPlacementOption = createPlacementOption(getString(R.string.app_native_slot_bottom),
                adConfig.getNativeBannerUnitId());
        addPlacementOption(drawPlacementOption);
        addPlacementOption(bottomPlacementOption);
        if (availablePlacementOptions.isEmpty()) {
            currentPlacementLabel = null;
            currentPlacementId = null;
            return;
        }
        PlacementOption defaultOption = availablePlacementOptions.get(0);
        currentPlacementLabel = defaultOption.label;
        currentPlacementId = defaultOption.placementId;
    }

    @Nullable
    private PlacementOption createPlacementOption(String label, String placementId) {
        if (TextUtils.isEmpty(placementId)) {
            return null;
        }
        String normalizedPlacementId = placementId.trim();
        if (normalizedPlacementId.isEmpty()) {
            return null;
        }
        return new PlacementOption(label, normalizedPlacementId);
    }

    private void addPlacementOption(@Nullable PlacementOption option) {
        if (option != null) {
            availablePlacementOptions.add(option);
        }
    }

    private boolean hasAvailablePlacement() {
        return !availablePlacementOptions.isEmpty() && !TextUtils.isEmpty(currentPlacementId);
    }

    private boolean hasSlot() {
        return mFeedLoader != null && mFeedLoader.hasSlot();
    }

    private String missingSlotTip() {
        return mFeedLoader == null ? "信息流加载器未初始化" : mFeedLoader.getMissingSlotTip();
    }

    @NonNull
    private String currentPlacementForLog() {
        return TextUtils.isEmpty(currentPlacementLabel) ? getString(R.string.app_native_slot_none) :
                currentPlacementLabel;
    }

    private void updatePlacementUI() {
        boolean hasPlacement = hasSlot();
        boolean showSettingCard = selfRender && availablePlacementOptions.size() > 1;
        mLayoutAdSettingCard.setVisibility(showSettingCard ? View.VISIBLE : View.GONE);
        mLayoutAdSlotTabs.setVisibility(showSettingCard ? View.VISIBLE : View.GONE);
        bindPlacementTab(mTVDrawTab, drawPlacementOption);
        bindPlacementTab(mTVBottomTab, bottomPlacementOption);
        updateActionEnabledState(hasPlacement);
        if (!hasPlacement) {
            resetPreviewState();
        }
    }

    private void bindPlacementTab(@NonNull TextView tabView, @Nullable PlacementOption option) {
        if (option == null) {
            tabView.setVisibility(View.GONE);
            return;
        }
        boolean isSelected = TextUtils.equals(option.placementId, currentPlacementId);
        tabView.setVisibility(View.VISIBLE);
        tabView.setText(option.label);
        tabView.setSelected(isSelected);
        tabView.setTextColor(ContextCompat.getColor(this, isSelected ? android.R.color.white :
                R.color.app_text_secondary));
        tabView.setAlpha(1F);
    }

    private void updateActionEnabledState(boolean enabled) {
        mTVLoadAdBtn.setEnabled(enabled);
        mTVIsAdReadyBtn.setEnabled(enabled);
        mTVShowAdBtn.setEnabled(enabled);
        mTVLoadAdBtn.setAlpha(enabled ? 1F : 0.5F);
        mTVIsAdReadyBtn.setAlpha(enabled ? 1F : 0.5F);
        mTVShowAdBtn.setAlpha(enabled ? 1F : 0.5F);
    }

    private void switchPlacement(PlacementOption option) {
        if (option == null || TextUtils.equals(currentPlacementId, option.placementId)) {
            return;
        }
        currentPlacementLabel = option.label;
        currentPlacementId = option.placementId;
        destroyAd();
        releaseFeedLoader();
        if (selfRender) {
            recreateNativeAdView();
        } else {
            recreateExpressAdView();
        }
        resetPreviewState();
        initFeedLoader();
        updatePlacementUI();
        logConsole.info("切换广告位: " + currentPlacementLabel);
    }

    private void recreateNativeAdView() {
        if (!(mPanel instanceof ViewGroup)) {
            return;
        }
        ViewGroup panelGroup = (ViewGroup) mPanel;
        panelGroup.removeAllViews();
        RichLMNativeAdView nativeAdView = new RichLMNativeAdView(this);
        nativeAdView.setId(R.id.native_ad_view);
        nativeAdView.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        nativeAdView.setBackgroundResource(android.R.color.transparent);
        LayoutInflater.from(this).inflate(R.layout.layout_native_self, nativeAdView, true);
        panelGroup.addView(nativeAdView);
        mATNativeView = nativeAdView;
    }

    private boolean isMute = true;

    private void initAdNativeListener(RichLMNativeAd mNativeAd) {
        videoStart.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                logConsole.info("点击视频播放");
                mNativeAd.startVideo();
            }
        });
        videoPause.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                logConsole.info("点击视频暂停");
                mNativeAd.pauseVideo();
            }
        });

        /*mNativeAd.setCustomDownloadConfirmListener(new RichLMCustomDownloadConfirmListener() {
            @Override public void onDownloadConfirm(Context context, Bundle bundle,
                                                    AdbidDownloadConfirmCallback callback) {
                new AlertDialog.Builder(context)
                        .setTitle("这是一个广告测试弹框")
                        .setPositiveButton("确定", (dialog, which) -> {
                            // 处理“确定”
                            if (callback!=null){
                                callback.onConfirm();
                            }
                        })
                        .setNegativeButton("取消", (dialog, which) -> {
                            // 处理“取消”
                            if (callback!=null){
                                callback.onCancel();
                            }
                        })
                        .setNeutralButton("关闭", (dialog, which) -> {
                            // 处理“关闭”
                            if (callback!=null){
                                callback.onConfirm();
                            }
                        })
                        .setCancelable(false) // 可选：点击外部不关闭
                        .show();
            }
        });*/
        videoMuteChange.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                isMute = !isMute;
                videoMuteChange.setText(isMute ? "打开声音" : "关闭声音");
                mNativeAd.setMuted(isMute);
                logConsole.info("视频静音切换: " + (isMute ? "静音" : "有声"));
            }
        });
        mNativeAd.setVideoListener(new RichLMNativeVideoListener() {
            @Override public void onVideoStart() {
                logText("video status: start");
            }

            @Override public void onVideoPause() {
                logText("video status: pause");
            }

            @Override public void onVideoResume() {
                logText("video status: resume");
            }

            @Override public void onVideoComplete() {
                logText("video status: end");
            }

            @Override public void onVideoError(RichLMError var1) {
                logText("video status: error " + var1.getMessage());
            }

            @Override public void onVideoProgressUpdate(long var1, long var3) {
                if (var3 == 0) {
                    return;
                }
                int progress = (int) (var1 * 100F / var3);
                progressText("video progress：" + progress + "%");
            }
        });
        mNativeAd.setDownLoadListener(new RichLMAppDownLoadListener() {
            @Override public void onDownloadPaused(int progress) {
                logText("download status: pause");
            }

            @Override public void onDownloadStarted() {
                logText("download status: start");
            }

            @Override public void onDownloadProgressUpdate(int progress) {
                progressText("download progress：" + progress + "%");
            }

            @Override public void onDownloadFinished() {
                logText("download status: finish");
            }

            @Override public void onDownloadResume(int progress) {
                logText("download status: resume");
            }

            @Override public void onDownloadFailed(RichLMError error) {
                logText("download status: fail");
            }


            @Override public void onInstalled() {
                logText("download status: apk install");
            }
        });
    }

    private void logText(String msg) {
        logConsole.info(msg);
    }

    private void progressText(String msg) {
        logConsole.info(msg);
    }

    private void showToast(String msg) {
        Toast.makeText(NativeAdActivity.this, msg, Toast.LENGTH_SHORT).show();
    }


    @Override protected void onDestroy() {
        super.onDestroy();
        destroyAd();
        releaseFeedLoader();
        logConsole.unbind();
    }

    private void destroyAd() {
        if (mNativeAd != null) {
            mNativeAd.destroy();
            mNativeAd = null;
        }
        if (mExpressAd != null) {
            mExpressAd.destroy();
            mExpressAd = null;
        }
    }

    private void releaseFeedLoader() {
        if (mFeedLoader != null) {
            mFeedLoader.destroy();
            mFeedLoader = null;
        }
    }

    private void resetPreviewState() {
        mPanel.setVisibility(View.INVISIBLE);
        videoControl.setVisibility(View.INVISIBLE);
    }


    @SuppressLint("NonConstantResourceId") @Override public void onClick(View v) {
        if (v == null) return;
        if (v.getId() == R.id.load_ad_btn) {
            loadAd();
        } else if (v.getId() == R.id.is_ad_ready_btn) {
            isAdReady();
        } else if (v.getId() == R.id.show_ad_btn) {
            showAd();
        } else if (v.getId() == R.id.tab_draw) {
            switchPlacement(drawPlacementOption);
        } else if (v.getId() == R.id.tab_bottom) {
            switchPlacement(bottomPlacementOption);
        }
    }
}
