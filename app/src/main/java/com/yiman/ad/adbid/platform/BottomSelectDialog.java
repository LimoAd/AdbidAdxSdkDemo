package com.yiman.ad.adbid.platform;

import static com.yiman.ad.adbid.platform.PlatformManager.save;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.yiman.ad.adbid.R;
import com.yiman.ad.ui.BottomDialogHelper;

import java.util.List;

/** Adbid：多选调试平台弹框。 */
public class BottomSelectDialog extends Dialog {
    private RecyclerView mRecyclerView;
    private SelectAdapter mAdapter;
    private Button mBtnConfirm;
    private CheckBox mCbSelectAll;
    private TextView mTvSelectedSummary;
    private OnConfirmClickListener mListener;
    private List<ItemModel> mItemList;

    public BottomSelectDialog(@NonNull Context context, OnConfirmClickListener listener) {
        super(context, R.style.BottomDialog);
        this.mListener = listener;
        mItemList = PlatformManager.getDialogList();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_bottom_select);
        initView();
        setListener();
    }

    private void initView() {
        mRecyclerView = findViewById(R.id.recyclerView);
        mBtnConfirm = findViewById(R.id.btn_confirm);
        mCbSelectAll = findViewById(R.id.cb_select_all);
        mTvSelectedSummary = findViewById(R.id.tv_selected_summary);

        boolean isSelectAll = true;
        for (ItemModel itemModel : mItemList) {
            if (!itemModel.isSelected()) {
                isSelectAll = false;
                break;
            }
        }
        mCbSelectAll.setChecked(isSelectAll);
        updateSelectedSummary();

        mRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        mAdapter = new SelectAdapter(mItemList, mCbSelectAll, this::updateSelectedSummary);
        mRecyclerView.setAdapter(mAdapter);
    }

    private void setListener() {
        mBtnConfirm.setOnClickListener(v -> {
            if (mListener != null) {
                save(mItemList);
                mListener.onConfirmClick();
            }
            dismiss();
        });
    }

    private void updateSelectedSummary() {
        int count = 0;
        for (ItemModel itemModel : mItemList) {
            if (itemModel.isSelected()) {
                count++;
            }
        }
        mTvSelectedSummary.setText(getContext().getString(R.string.app_platform_dialog_summary,
                count, mItemList.size()));
    }

    public interface OnConfirmClickListener {
        void onConfirmClick();
    }

    @Override
    public void show() {
        super.show();
        BottomDialogHelper.applyBottomStyle(this);
    }
}
