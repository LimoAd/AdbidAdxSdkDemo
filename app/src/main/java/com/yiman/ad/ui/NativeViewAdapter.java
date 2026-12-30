package com.yiman.ad.ui;


import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.annotation.SuppressLint;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.hy.richmob.lm.media.AdMaterialType;
import com.hy.richmob.lm.media.RichLMAdInfo;
import com.hy.richmob.lm.media.RichLMError;
import com.hy.richmob.lm.media.nativeAd.RichLMNativeAd;
import com.hy.richmob.lm.media.nativeAd.RichLMNativeAdView;
import com.hy.richmob.lm.media.nativeAd.RichLMNativeEventListener;
import com.hy.richmob.lm.media.nativeAd.RichLMNativeVideoListener;
import com.hy.richmob.lm.media.nativeExpress.RichLMNativeExpressAd;
import com.hy.richmob.lm.utils.ViewUtils;
import com.bumptech.glide.Glide;
import com.yiman.ad.adbid.R;
import com.yiman.ad.adbid.bean.TestShopBean;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@SuppressWarnings("unused")
public class NativeViewAdapter extends RecyclerView.Adapter {
    public final static int NEWS = 0;
    public final static int NATIVE = 2;
    public final static int EXPRESS = 1;

    private final List<TestShopBean> list;

    private final ConsoleCallback consoleCallback;

    public NativeViewAdapter(List<TestShopBean> list, ConsoleCallback consoleCallback) {
        this.consoleCallback = consoleCallback;
        this.list = list;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == EXPRESS) {
            View view = View.inflate(parent.getContext(), R.layout.item_native_express_ad, null);
            return new NativeExpressAdHolder(view);
        } else if (viewType == NATIVE) {
            View view = View.inflate(parent.getContext(), R.layout.activity_feedtest_item, null);
            return new NativeAdHolder(view);
        } else {
            View view = View.inflate(parent.getContext(), R.layout.activity_feedtest_item, null);
            return new InfoHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, @SuppressLint("RecyclerView") int position) {
        if (holder instanceof NativeExpressAdHolder) {
            bindExpress((NativeExpressAdHolder) holder, position);
        } else if (holder instanceof NativeAdHolder) {
            RichLMNativeAd nativeAd = getItem(position).nativeAd;
            NativeAdHolder nativeHolder = (NativeAdHolder) holder;
            String imageUrl;
            View mediaView = nativeAd.getMediaView();
            List<View> clickViews = new ArrayList<>();
            bindAssetViews(nativeHolder);
            resetMediaArea(nativeHolder);
            if (nativeAd.getAdMaterialType() == AdMaterialType.VIDEO && mediaView != null) {
                nativeHolder.testImg.setVisibility(GONE);
                nativeHolder.videoLayout.setVisibility(VISIBLE);
                ViewUtils.removeFromParent(mediaView);
                nativeHolder.videoLayout.addView(mediaView, new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                clickViews.add(nativeHolder.videoLayout);
                nativeAd.setVideoListener(new RichLMNativeVideoListener() {

                    @Override
                    public void onVideoStart() {
                        if (null != consoleCallback)
                            consoleCallback.printMsg("视频开始播放: " + nativeAd.getTitle());
                    }

                    @Override
                    public void onVideoPause() {
                        if (null != consoleCallback)
                            consoleCallback.printMsg("视频暂停播放: " + nativeAd.getTitle());
                    }

                    @Override
                    public void onVideoResume() {
                        if (null != consoleCallback)
                            consoleCallback.printMsg("视频继续播放: " + nativeAd.getTitle());
                    }

                    @Override
                    public void onVideoComplete() {
                        if (null != consoleCallback)
                            consoleCallback.printMsg("视频播放完成: " + nativeAd.getTitle());
                    }

                    @Override
                    public void onVideoError(RichLMError var1) {
                        if (null != consoleCallback)
                            consoleCallback.printMsg("视频播放出错: " + var1.getMessage());
                    }


                    @Override
                    public void onVideoProgressUpdate(long current, long total) {
                        if (null != consoleCallback)
                            consoleCallback.printMsg("视频播放进度: " + current + "/" + total);
                    }
                });
            } else if (nativeAd.getAdMaterialType() == AdMaterialType.IMAGE && !TextUtils.isEmpty(nativeAd.getMainImageUrl())) {
                nativeHolder.testImg.setVisibility(VISIBLE);
                nativeHolder.videoLayout.setVisibility(GONE);

                imageUrl = nativeAd.getMainImageUrl();
                ImageView img = nativeHolder.testImg;
                img.setScaleType(ImageView.ScaleType.FIT_CENTER);
                Glide.with(img).load(imageUrl).into(img);
                clickViews.add(img);
            } else if (nativeAd.getAdMaterialType() == AdMaterialType.MULTIPLE_IMAGE && nativeAd.getImageUrlList() != null && !nativeAd.getImageUrlList().isEmpty()) {
                nativeHolder.testImg.setVisibility(VISIBLE);
                nativeHolder.videoLayout.setVisibility(GONE);
                imageUrl = nativeAd.getImageUrlList().get(0);
                ImageView img = nativeHolder.testImg;
                img.setScaleType(ImageView.ScaleType.FIT_CENTER);
                Glide.with(img).load(imageUrl).into(img);
                clickViews.add(img);
            } else {
                // Keep the media slot visible after RecyclerView reuse even when the SDK does not expose a usable asset.
                nativeHolder.testImg.setVisibility(VISIBLE);
                nativeHolder.videoLayout.setVisibility(GONE);
            }
            nativeHolder.titleTv.setText(nativeAd.getTitle());
            nativeHolder.timeTv.setText("广告");
            clickViews.add(nativeHolder.titleTv);

            (nativeHolder.closeBtn).setVisibility(VISIBLE);
            nativeAd.setEventListener(new RichLMNativeEventListener() {
                @Override
                public void onImpression(@NonNull RichLMNativeAdView view, @NonNull RichLMAdInfo adInfo) {
                    if (null != consoleCallback) consoleCallback.printMsg("信息流曝光成功");
                }

                @Override
                public void onNativeAdClick(@NonNull RichLMNativeAdView view, @NonNull RichLMAdInfo adInfo) {
                    if (null != consoleCallback) consoleCallback.printMsg("信息流被点击");
                }

                @Override
                public void onAdClose(@Nullable RichLMNativeAdView view) {
                    if (null != consoleCallback) consoleCallback.printMsg("信息流已关闭");
                    list.remove(holder.getAdapterPosition());
                    notifyDataSetChanged();
                }
            });

            //信息流自渲染
            nativeAd.registerViews(nativeHolder.nativeLayout, clickViews, nativeHolder.closeBtn);
        } else {
            ((InfoHolder) holder).titleTv.setText(getItem(position).title);
            ((InfoHolder) holder).authorTv.setText(getItem(position).shareUser);
            ((InfoHolder) holder).timeTv.setText(new Date(getItem(position).publishTime).toLocaleString());
            holder.itemView.setOnClickListener(v -> {
            });
            ImageView img = ((InfoHolder) holder).testImg;
            String[] imgUlrs = {"https://q4.itc.cn/images01/20240305/07a6c1f603984e69a631288952f5347c.jpeg", "https://q5.itc.cn/images01/20250630/06beb11d47414e19bbf6dc1a062194fe.jpeg", "https://img0.baidu.com/it/u=68977182,2518794064&fm=253&fmt=auto&app=138&f=JPEG?w=439&h=552", "https://q6.itc.cn/q_70/images03/20240411/96dd36d55e1645b083273924998ff7bc.png", "https://img0.baidu.com/it/u=2062646163,2646513048&fm=253&fmt=auto&app=138&f=JPEG?w=916&h=516", "https://pics6.baidu.com/feed/d009b3de9c82d1588ef78a2b4896a1d4bd3e4258.jpeg@f_auto?token=750f89c05337ce46175cccbe8350bc3f"};
            Glide.with(img).load(imgUlrs[position % 6]).into(img);
        }
    }

    private void bindExpress(@NonNull NativeExpressAdHolder holder, int position) {
        if (position < 0 || position >= list.size()) {
            return;
        }
        RichLMNativeExpressAd ad = list.get(position).nativeExpressAd;
        if (ad == null || holder.adView == null) {
            return;
        }
        ad.setEventListener(new RichLMNativeEventListener() {
            @Override public void onImpression(@NonNull RichLMNativeAdView view,
                                               @NonNull RichLMAdInfo adInfo) {
                if (null != consoleCallback) consoleCallback.printMsg("模版信息流曝光成功");
            }

            @Override public void onNativeAdClick(@NonNull RichLMNativeAdView view,
                                                  @NonNull RichLMAdInfo adInfo) {
                if (null != consoleCallback) consoleCallback.printMsg("模版信息流被点击");
            }

            @Override public void onAdClose(@Nullable RichLMNativeAdView view) {
                if (null != consoleCallback) consoleCallback.printMsg("模版信息流已关闭");
                int index = holder.getBindingAdapterPosition();
                if (index >= 0 && index < list.size()) {
                    list.remove(index);
                    notifyItemRemoved(index);
                }
            }
        });
        ad.registerViews(holder.adView);
    }

    public TestShopBean getItem(int position) {
        return list.get(position);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    @Override
    public int getItemViewType(int position) {
        return list.get(position).itemType;
    }

    private void bindAssetViews(@NonNull NativeAdHolder holder) {
        holder.nativeLayout.setTitleView(holder.titleTv);
        holder.nativeLayout.setMainImageView(holder.testImg);
        holder.nativeLayout.setMutiImageView(holder.videoLayout);
    }

    private void resetMediaArea(@NonNull NativeAdHolder holder) {
        Glide.with(holder.testImg).clear(holder.testImg);
        holder.testImg.setImageDrawable(null);
        holder.testImg.setVisibility(VISIBLE);
        holder.videoLayout.removeAllViews();
        holder.videoLayout.setVisibility(GONE);
    }

    private static class InfoHolder extends RecyclerView.ViewHolder {
        TextView titleTv;
        TextView authorTv;
        TextView timeTv;
        ImageView testImg;
        ImageView closeBtn;

        public InfoHolder(View itemView) {
            super(itemView);
            titleTv = itemView.findViewById(R.id.titleTv);
            authorTv = itemView.findViewById(R.id.authorTv);
            timeTv = itemView.findViewById(R.id.timeTv);
            testImg = itemView.findViewById(R.id.testImg);
            closeBtn = itemView.findViewById(R.id.closeBtn);
        }
    }


    private static class NativeExpressAdHolder extends RecyclerView.ViewHolder {
        RichLMNativeAdView adView;

        public NativeExpressAdHolder(View itemView) {
            super(itemView);
            adView = itemView.findViewById(R.id.native_express_ad_view);
        }
    }

    private static class NativeAdHolder extends RecyclerView.ViewHolder {

        RichLMNativeAdView nativeLayout;
        TextView titleTv;
        TextView authorTv;
        TextView timeTv;
        ImageView testImg;
        ImageView closeBtn;

        RelativeLayout videoLayout;

        public NativeAdHolder(View itemView) {
            super(itemView);
            videoLayout = itemView.findViewById(R.id.videoLayout);
            nativeLayout = itemView.findViewById(R.id.parent_layout);
            titleTv = itemView.findViewById(R.id.titleTv);
            authorTv = itemView.findViewById(R.id.authorTv);
            timeTv = itemView.findViewById(R.id.timeTv);
            testImg = itemView.findViewById(R.id.testImg);
            closeBtn = itemView.findViewById(R.id.closeBtn);
        }
    }

    public interface ConsoleCallback {

        void printMsg(String s);
    }
}
