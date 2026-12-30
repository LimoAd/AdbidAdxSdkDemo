package com.yiman.ad.ui;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.hy.richmob.lm.media.RichLMAdInfo;
import com.hy.richmob.lm.media.RichLMError;
import com.hy.richmob.lm.media.nativeAd.RichLMNativeAd;
import com.hy.richmob.lm.media.nativeAd.RichLMNativeAdView;
import com.hy.richmob.lm.media.nativeAd.RichLMNativeEventListener;
import com.hy.richmob.lm.media.nativeAd.RichLMNativeVideoListener;
import com.hy.richmob.lm.media.nativeExpress.RichLMNativeExpressAd;
import com.hy.richmob.lm.utils.ViewUtils;
import com.yiman.ad.BaseActivity;
import com.yiman.ad.DemoRequestUtils;
import com.yiman.ad.adbid.AdConfig;
import com.yiman.ad.adbid.R;
import com.yiman.ad.adbid.utils.BindViewUtils;
import com.yiman.ad.adbid.view.TitleBar;
import com.yiman.ad.load.NativeFeedLoad;
import com.yiman.ad.load.NativeFeedLoadFactory;
import com.yiman.ad.log.MainLogConsole;
import com.youth.banner.Banner;
import com.youth.banner.adapter.BannerAdapter;
import com.youth.banner.indicator.CircleIndicator;

import java.util.ArrayList;
import java.util.List;

/**
 * 信息流轮播复现页：4 页轮播中第 3 页（下标 2）展示自渲染信息流广告，
 * 广告加载方式与 {@link NativeAdActivity} 一致。
 */
public class NativeAdCarouselActivity extends BaseActivity {

    private static final int CAROUSEL_PAGE_COUNT = 4;
    private static final int CAROUSEL_AD_PAGE_INDEX = 2;

    private final MainLogConsole logConsole = new MainLogConsole();

    private Banner<Integer, CarouselBannerAdapter> mBanner;
    private FrameLayout containerFl;
    private NativeFeedLoad feedLoader;
    private boolean selfRender;
    private RichLMNativeAd mNativeAd;
    private RichLMNativeExpressAd mExpressAd;
    private String placementId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_native_carousel);
        selfRender = getIntent().getBooleanExtra(NativeFeedLoad.EXTRA_SELF_RENDER, true);
        TitleBar titleBar = findViewById(R.id.title_bar);
        titleBar.setTitle(selfRender ? R.string.app_section_native_carousel
                : R.string.app_section_native_express_sdk);
        titleBar.setListener(view -> finish());
        logConsole.bind(findViewById(R.id.scroll_log), findViewById(R.id.text_log));

        initLoader();
        placementId = feedLoader.getUnitId();
        initCarousel();
        loadAd();
    }

    private void initLoader() {
        feedLoader = NativeFeedLoadFactory.create(this, selfRender, null,
                new NativeFeedLoad.Listener() {
            @Override public void onSelfRenderLoaded(@NonNull RichLMNativeAd ad) {
                logConsole.success("信息流加载成功");
                showAd(ad);
            }

            @Override public void onExpressLoaded(@NonNull RichLMNativeExpressAd ad) {
                logConsole.success("模版信息流加载成功");
                showExpressAd(ad);
            }

            @Override public void onFailed(@NonNull String message) {
                logConsole.error("信息流加载失败: " + message);
                showTip("广告加载失败");
            }
        });
    }

    private void initCarousel() {
        containerFl = new FrameLayout(this);
        containerFl.addView(createCarouselTip("广告加载中…"));

        mBanner = findViewById(R.id.loopBanner);
        List<Integer> pages = new ArrayList<>();
        for (int i = 0; i < CAROUSEL_PAGE_COUNT; i++) {
            pages.add(i);
        }
        mBanner.addBannerLifecycleObserver(this);
        mBanner.setIndicator(new CircleIndicator(this));
        mBanner.setAdapter(new CarouselBannerAdapter(pages));
        mBanner.isAutoLoop(true);
        mBanner.setLoopTime(3000);
        mBanner.start();
    }

    private void loadAd() {
        if (feedLoader == null || !feedLoader.hasSlot()) {
            logConsole.warning(feedLoader == null ? "信息流加载器未初始化"
                    : feedLoader.getMissingSlotTip());
            showTip("无可用广告位");
            return;
        }
        logConsole.info("开始加载" + (selfRender ? "自渲染" : "模版") + "信息流，广告位: "
                + placementId);
        feedLoader.load();
    }

    private void showAd(@NonNull RichLMNativeAd nativeAd) {
        if (mNativeAd != null) {
            mNativeAd.destroy();
        }
        mNativeAd = nativeAd;
        mNativeAd.setEventListener(new RichLMNativeEventListener() {
            @Override
            public void onImpression(@NonNull RichLMNativeAdView view, @NonNull RichLMAdInfo adInfo) {
                logConsole.success("信息流曝光成功");
            }

            @Override
            public void onNativeAdClick(@NonNull RichLMNativeAdView view, @NonNull RichLMAdInfo adInfo) {
                logConsole.info("信息流被点击");
            }

            @Override
            public void onAdClose(@Nullable RichLMNativeAdView view) {
                logConsole.warning("信息流已关闭");
            }
        });
        mNativeAd.setVideoListener(new RichLMNativeVideoListener() {
            @Override
            public void onVideoStart() {
                logConsole.info("视频开始播放");
            }

            @Override
            public void onVideoPause() {
                logConsole.info("视频播放暂停");
            }

            @Override
            public void onVideoResume() {
                logConsole.info("视频播放继续");
            }

            @Override
            public void onVideoComplete() {
                logConsole.info("视频播放完毕");
            }

            @Override
            public void onVideoError(RichLMError error) {
                logConsole.error("视频播放失败: " + error.getMessage());
            }

            @Override
            public void onVideoProgressUpdate(long current, long duration) {
                logConsole.info("视频进度: " + current + "/" + duration);
            }
        });

        RichLMNativeAdView nativeAdView = new RichLMNativeAdView(this);
        nativeAdView.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        LayoutInflater.from(this).inflate(R.layout.layout_native_self, nativeAdView, true);
        BindViewUtils.registerView(this, mNativeAd, nativeAdView);

        containerFl.removeAllViews();
        containerFl.addView(nativeAdView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        logConsole.success("广告已加入轮播第 " + (CAROUSEL_AD_PAGE_INDEX + 1) + " 页");
    }

    private void showExpressAd(@NonNull RichLMNativeExpressAd ad) {
        if (mExpressAd != null && mExpressAd != ad) {
            mExpressAd.destroy();
        }
        mExpressAd = ad;
        ad.setEventListener(new RichLMNativeEventListener() {
            @Override public void onImpression(@NonNull RichLMNativeAdView view,
                                               @NonNull RichLMAdInfo adInfo) {
                logConsole.success("模版信息流曝光成功");
            }

            @Override public void onNativeAdClick(@NonNull RichLMNativeAdView view,
                                                  @NonNull RichLMAdInfo adInfo) {
                logConsole.info("模版信息流被点击");
            }

            @Override public void onAdClose(@NonNull RichLMNativeAdView view) {
                logConsole.warning("模版信息流已关闭");
                showTip("广告已关闭");
            }
        });
        ad.setVideoListener(new RichLMNativeVideoListener() {
            @Override public void onVideoStart() {
                logConsole.info("视频开始播放");
            }

            @Override public void onVideoPause() {
                logConsole.info("视频播放暂停");
            }

            @Override public void onVideoResume() {
                logConsole.info("视频播放继续");
            }

            @Override public void onVideoComplete() {
                logConsole.info("视频播放完毕");
            }

            @Override public void onVideoError(RichLMError error) {
                logConsole.error("视频播放失败: " + error.getMessage());
            }

            @Override public void onVideoProgressUpdate(long current, long duration) {
                logConsole.info("视频进度: " + current + "/" + duration);
            }
        });

        RichLMNativeAdView nativeAdView = new RichLMNativeAdView(this);
        containerFl.removeAllViews();
        containerFl.addView(nativeAdView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        ad.registerViews(nativeAdView);
        logConsole.success("模版广告已加入轮播第 " + (CAROUSEL_AD_PAGE_INDEX + 1) + " 页");
    }

    private void showTip(String tip) {
        containerFl.removeAllViews();
        containerFl.addView(createCarouselTip(tip));
    }

    private View createCarouselTip(String tip) {
        TextView tipTv = new TextView(this);
        tipTv.setText(tip);
        tipTv.setTextSize(16f);
        tipTv.setTextColor(Color.DKGRAY);
        tipTv.setGravity(Gravity.CENTER);
        tipTv.setBackgroundColor(0xFFE0E0E0);
        return tipTv;
    }

    private FrameLayout createCarouselTestPage(int index) {
        FrameLayout page = new FrameLayout(this);
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{0xFFFF6B6B, 0xFFFFFFFF});
        bg.setCornerRadius(dp2px(10));
        page.setBackground(bg);

        TextView tv = new TextView(this);
        tv.setText("测试内容 " + (index + 1));
        tv.setTextSize(20f);
        tv.setTextColor(Color.BLACK);
        tv.setGravity(Gravity.CENTER);
        page.addView(tv, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        return page;
    }

    private int dp2px(float dp) {
        return (int) (dp * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onDestroy() {
        if (mBanner != null) {
            mBanner.destroy();
        }
        if (mNativeAd != null) {
            mNativeAd.destroy();
            mNativeAd = null;
        }
        if (mExpressAd != null) {
            mExpressAd.destroy();
            mExpressAd = null;
        }
        if (feedLoader != null) {
            feedLoader.destroy();
            feedLoader = null;
        }
        logConsole.unbind();
        super.onDestroy();
    }

    /**
     * 与线上轮播一致的容器迁移策略：广告容器跟随当前页复用挂载，
     * 非广告页绑定时若持有广告容器则摘下，制造频繁的 attach/detach。
     */
    private class CarouselBannerAdapter extends BannerAdapter<Integer, CarouselBannerAdapter.CarouselHolder> {

        CarouselBannerAdapter(List<Integer> datas) {
            super(datas);
        }

        @Override
        public CarouselHolder onCreateHolder(ViewGroup parent, int viewType) {
            FrameLayout itemView = new FrameLayout(parent.getContext());
            itemView.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            return new CarouselHolder(itemView);
        }

        @Override
        public void onBindView(CarouselHolder holder, Integer data, int position, int size) {
            FrameLayout itemView = holder.itemView;
            if (position == CAROUSEL_AD_PAGE_INDEX) {
                itemView.removeAllViews();
                ViewGroup parent = (ViewGroup) containerFl.getParent();
                if (parent != null) {
                    parent.removeView(containerFl);
                }
                itemView.addView(containerFl, new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT));
            } else {
                if (containerFl.getParent() == itemView) {
                    itemView.removeView(containerFl);
                }
                itemView.removeAllViews();
                itemView.addView(createCarouselTestPage(position));
            }
        }

        class CarouselHolder extends RecyclerView.ViewHolder {
            final FrameLayout itemView;

            CarouselHolder(FrameLayout itemView) {
                super(itemView);
                this.itemView = itemView;
            }
        }
    }
}
