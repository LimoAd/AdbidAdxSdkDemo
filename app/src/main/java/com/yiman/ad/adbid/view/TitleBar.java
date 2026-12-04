package com.yiman.ad.adbid.view;

import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.yiman.ad.adbid.R;

public class TitleBar extends RelativeLayout {

    private TextView mTextView;
    private OnClickListener mListener;

    public TitleBar(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        LayoutInflater.from(context).inflate(R.layout.include_title_bar, this, true);

        mTextView = findViewById(R.id.tv_title);
        mTextView.setTypeface(Typeface.defaultFromStyle(Typeface.BOLD));
        findViewById(R.id.iv_back).setOnClickListener(v -> {
            if (mListener != null) {
                mListener.onClick(v);
            }
        });
    }

    public void setTitle(int titleResId) {
        mTextView.setText(titleResId);
    }

    public void setListener(OnClickListener listener) {
        mListener = listener;
    }
}
