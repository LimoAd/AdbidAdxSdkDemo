package com.yiman.ad.ui;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.hy.richmob.lm.media.RichLMError;
import com.hy.richmob.lm.media.nativeAd.RichLMNativeAd;
import com.hy.richmob.lm.media.nativeExpress.RichLMNativeExpressAd;
import com.yiman.ad.BaseActivity;
import com.yiman.ad.adbid.R;
import com.yiman.ad.adbid.bean.TestShopBean;
import com.yiman.ad.adbid.view.TitleBar;
import com.yiman.ad.load.NativeFeedLoad;
import com.yiman.ad.load.NativeFeedLoadFactory;

import org.json.JSONArray;
import org.json.JSONTokener;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class NativeAdRecycleActivity extends BaseActivity implements NativeViewAdapter.ConsoleCallback {

    protected RecyclerView recyclerView;
    protected NativeViewAdapter adapter;

    protected List<TestShopBean> list = new ArrayList<>();
    private boolean selfRender;
    private NativeFeedLoad feedLoader;


    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_native_rcy);
        selfRender = getIntent().getBooleanExtra(NativeFeedLoad.EXTRA_SELF_RENDER, true);
        feedLoader = NativeFeedLoadFactory.create(this, selfRender, null,
                new NativeFeedLoad.Listener() {
            @Override public void onSelfRenderLoaded(@NonNull RichLMNativeAd ad) {
                TestShopBean bean = new TestShopBean();
                bean.itemType = NativeViewAdapter.NATIVE;
                bean.nativeAd = ad;
                insertAdBean(bean);
                printMsg("信息流加载成功");
            }

            @Override public void onExpressLoaded(@NonNull RichLMNativeExpressAd ad) {
                TestShopBean bean = new TestShopBean();
                bean.itemType = NativeViewAdapter.EXPRESS;
                bean.nativeExpressAd = ad;
                insertAdBean(bean);
                printMsg("模版信息流加载成功");
            }

            @Override public void onFailed(@NonNull String message) {
                printMsg("信息流加载失败: " + message);
            }
        });

        TitleBar titleBar=findViewById(R.id.title_bar);
        titleBar.setTitle(selfRender ? R.string.app_section_native
                : R.string.app_section_native_express_sdk);
        titleBar.setListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                finish();
            }
        });
        recyclerView = findViewById(R.id.recycle);
        LinearLayoutManager manager = new LinearLayoutManager(this, RecyclerView.VERTICAL, false);
        recyclerView.setLayoutManager(manager);
        adapter = new NativeViewAdapter(list, this);
        recyclerView.setAdapter(adapter);
        recyclerView.addItemDecoration(new DividerItemDecoration(this, RecyclerView.VERTICAL));
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                if (isScrollToBottom(recyclerView)) {
                    loadData();
                }
            }

            @Override public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
            }
        });
        loadData();
    }

    public boolean isScrollToBottom(RecyclerView container) {
        LinearLayoutManager manager = (LinearLayoutManager) container.getLayoutManager();
        //当前屏幕所看到的子项个数
        int visibleCount = manager.findLastVisibleItemPosition();
        //当前RecyclerView的所有子项个数
        int totalCount = manager.getItemCount();
        if (visibleCount == list.size()) return true;
        //屏幕中最后一个可见子项的position
        int lastVisiblePosition = manager.findLastVisibleItemPosition();
        //RecyclerView的滑动状态
        int state = container.getScrollState();
        return lastVisiblePosition == totalCount - 1 && state == RecyclerView.SCROLL_STATE_IDLE;
    }

    JSONArray jsonArray = null;
    private boolean isLoading;

    public void loadData() {
        try {
            if (isLoading) {
                return;
            }
            isLoading = true;
            List<TestShopBean> feedBeanList = new ArrayList<>();
            if (jsonArray == null) {
//                打开存放在assets文件夹下面的json格式的文件并且放在文件输入流里面
                InputStreamReader inputStreamReader =
                        new InputStreamReader(getAssets().open("test.json"),
                                StandardCharsets.UTF_8);
                BufferedReader bufferedReader = new BufferedReader(inputStreamReader);
                String line;
                StringBuilder stringBuilder = new StringBuilder();
                while ((line = bufferedReader.readLine()) != null) {
                    stringBuilder.append(line);
                }
                bufferedReader.close();
                inputStreamReader.close();
                jsonArray = new JSONArray(new JSONTokener(stringBuilder.toString()));
            }
            //新建一个json对象，用它对数据进行操作
            for (int i = 0; i < jsonArray.length(); i++) {
                TestShopBean testFeedBean = new TestShopBean();
                testFeedBean.desc = jsonArray.getJSONObject(i).getString("desc");
                testFeedBean.title = jsonArray.getJSONObject(i).getString("title");
                testFeedBean.link = jsonArray.getJSONObject(i).getString("link");
                testFeedBean.author = jsonArray.getJSONObject(i).getString("author");
                testFeedBean.publishTime = jsonArray.getJSONObject(i).getLong("publishTime");
                testFeedBean.envelopePic = jsonArray.getJSONObject(i).getString("envelopePic");
                feedBeanList.add(testFeedBean);
            }
            list.addAll(feedBeanList);
            isLoading = false;
            requestAd();

        } catch (Exception e) {

        }
    }

    @SuppressLint("NotifyDataSetChanged") protected void requestAd() {
        if (feedLoader == null || !feedLoader.hasSlot()) {
            printMsg(feedLoader == null ? "信息流加载器未初始化" : feedLoader.getMissingSlotTip());
            return;
        }
        feedLoader.load();
    }

    private void insertAdBean(TestShopBean bean) {
        if (adapter.getItemCount() > 13) {
            list.add(adapter.getItemCount() - 2, bean);
            bean.pos = adapter.getItemCount() - 2;
        }
        adapter.notifyDataSetChanged();
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        if (feedLoader != null) {
            feedLoader.destroy();
            feedLoader = null;
        }
        for (TestShopBean bean : list) {
            if (bean.nativeAd != null) {
                bean.nativeAd.destroy();
                bean.nativeAd = null;
            }
            if (bean.nativeExpressAd != null) {
                bean.nativeExpressAd.destroy();
                bean.nativeExpressAd = null;
            }
        }
    }

    @Override public void printMsg(String s) {
        Log.i("AdbidSdkDemo", s);
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }
}
