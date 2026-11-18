package com.yiman.ad;

import android.app.Application;

import com.yiman.ad.adbid.AdConfig;
import com.yiman.ad.adbid.platform.PlatformManager;
import com.yiman.ad.utils.MMKVUtils;

public class MyApplication extends Application {
    public static Application myApplication;

    @Override
    public void onCreate() {
        super.onCreate();
        myApplication = this;
        MMKVUtils.init(this);

        // 每次启动从 JSON 读取配置；缓存应用/平台不在 JSON 中则回落默认
        AdConfig.syncOnStartup();

        //此处是demo的业务，不是广告初始化的功能，和广告无关
        PlatformManager.init();

        //广告初始化参照：AdbidAdLoad.init
    }
}
