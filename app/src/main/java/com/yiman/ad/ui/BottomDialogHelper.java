package com.yiman.ad.ui;

import android.app.Dialog;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.NonNull;

import com.yiman.ad.adbid.R;

/** 底部弹窗共用的展示效果（业务数据由各模块自己提供）。 */
public final class BottomDialogHelper {

    private BottomDialogHelper() {
    }

    public static void applyBottomStyle(@NonNull Dialog dialog) {
        Window window = dialog.getWindow();
        if (window == null) {
            return;
        }
        window.setGravity(Gravity.BOTTOM);
        window.setWindowAnimations(R.style.DialogAnimation_FromBottom);
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.WRAP_CONTENT);
        window.setDimAmount(0.28f);
    }
}
