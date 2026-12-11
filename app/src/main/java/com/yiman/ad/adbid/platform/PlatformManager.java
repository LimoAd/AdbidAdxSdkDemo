package com.yiman.ad.adbid.platform;

import android.text.TextUtils;

import com.yfanads.ads.az.media.AdBidPlatform;
import com.yfanads.ads.az.sdk.AdbidSdk;
import com.yfanads.ads.az.sdk.AdbidSdkConfiguration;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.yiman.ad.utils.MMKVUtils;

import androidx.annotation.NonNull;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/** Adbid 聚合：多选调试平台，写入 SDK 禁播列表。 */
public class PlatformManager {
    private static final Gson GSON = new Gson();
    private static final Type ITEM_LIST_TYPE =
            TypeToken.getParameterized(List.class, ItemModel.class).getType();
    private static List<ItemModel> mItemList = new ArrayList<>();

    public static void init() {
        // 每次启动以当前内置平台目录为准，再合并缓存中的勾选状态（丢弃已不存在的平台）
        List<ItemModel> catalog = buildDefaultCatalog();
        String data = MMKVUtils.getString("mItemList");
        if (!TextUtils.isEmpty(data)) {
            List<ItemModel> cached = GSON.fromJson(data, ITEM_LIST_TYPE);
            if (cached != null) {
                for (ItemModel item : catalog) {
                    for (ItemModel c : cached) {
                        if (c != null && TextUtils.equals(item.getAdBidPlatform(),
                                c.getAdBidPlatform())) {
                            item.setSelected(c.isSelected());
                            break;
                        }
                    }
                }
            }
        }
        mItemList = catalog;
        setConfig();
    }

    @NonNull
    private static List<ItemModel> buildDefaultCatalog() {
        List<ItemModel> list = new ArrayList<>();
        list.add(new ItemModel("领摩", true, AdBidPlatform.LM.getLabel()));
        list.add(new ItemModel("酷盈S2S", true, AdBidPlatform.KuYing.getLabel()));
        list.add(new ItemModel("瑞狮S2S", true, AdBidPlatform.Vlion.getLabel()));
        list.add(new ItemModel("穿山甲", true, AdBidPlatform.CSJ.getLabel()));
        list.add(new ItemModel("优量汇", true, AdBidPlatform.GDT.getLabel()));
        list.add(new ItemModel("快手", true, AdBidPlatform.KS.getLabel()));
        list.add(new ItemModel("汇川", true, AdBidPlatform.HuiChuan.getLabel()));
        list.add(new ItemModel("TopOn", true, AdBidPlatform.TaKu.getLabel()));
        list.add(new ItemModel("AdHub", true, AdBidPlatform.AMPS.getLabel()));
        list.add(new ItemModel("优必客思", true, AdBidPlatform.UBX.getLabel()));
        list.add(new ItemModel("Sigmob", true, AdBidPlatform.Sigmob.getLabel()));
        list.add(new ItemModel("美数", true, AdBidPlatform.MS.getLabel()));
        list.add(new ItemModel("Funlink", true, AdBidPlatform.FL.getLabel()));
        list.add(new ItemModel("萤石", true, AdBidPlatform.Ezviz.getLabel()));
        list.add(new ItemModel("脉盟", true, AdBidPlatform.MaiMeng.getLabel()));
        list.add(new ItemModel("快友", true, AdBidPlatform.KuaiYou.getLabel()));
        list.add(new ItemModel("聚推", true, AdBidPlatform.JuTui.getLabel()));
        return list;
    }

    private static void setConfig() {
        List<AdBidPlatform> notSelect = new ArrayList<>();
        for (ItemModel itemModel : mItemList) {
            if (!itemModel.isSelected()) {
                notSelect.add(AdBidPlatform.getByLabel(itemModel.getAdBidPlatform()));
            }
        }
        AdbidSdk.getInstance(AdbidSdkConfiguration.getApplication()).getSetting()
                .setForbidShowPlatformList(notSelect);
    }

    public static List<ItemModel> getList() {
        return mItemList;
    }

    public static List<ItemModel> getDialogList() {
        return GSON.fromJson(GSON.toJson(mItemList), ITEM_LIST_TYPE);
    }

    public static void save(List<ItemModel> listModel) {
        mItemList = listModel;
        setConfig();
        MMKVUtils.put("mItemList", GSON.toJson(listModel));
    }

    public static String getString() {
        List<AdBidPlatform> notSelect = new ArrayList<>();
        StringBuilder select = new StringBuilder();
        for (ItemModel itemModel : mItemList) {
            if (!itemModel.isSelected()) {
                notSelect.add(AdBidPlatform.getByLabel(itemModel.getAdBidPlatform()));
            } else {
                if (!TextUtils.isEmpty(select.toString())) {
                    select.append(",");
                }
                select.append(itemModel.getName());
            }
        }
        if (notSelect.isEmpty()) {
            return "全部";
        } else {
            return select.toString();
        }
    }

    public static int getSelectedCount() {
        int count = 0;
        for (ItemModel itemModel : mItemList) {
            if (itemModel.isSelected()) {
                count++;
            }
        }
        return count;
    }

    public static int getTotalCount() {
        return mItemList.size();
    }

    public static String getSummary() {
        int selectedCount = getSelectedCount();
        int totalCount = getTotalCount();
        if (selectedCount == 0) {
            return "未选择平台";
        }
        if (selectedCount == totalCount) {
            return "全部平台";
        }
        return "已选 " + selectedCount + " 个平台";
    }

    public static String getDisplayText() {
        return getDisplayText(mItemList);
    }

    public static String getDisplayText(List<ItemModel> itemList) {
        String value = getString(itemList);
        if ("全部".equals(value)) {
            return "已选: 全部平台";
        }
        if (TextUtils.isEmpty(value)) {
            return "已选: 暂无";
        }
        return "已选: " + value;
    }

    public static String getSelectedNamesText() {
        String value = getString();
        if ("全部".equals(value)) {
            return "全部平台";
        }
        if (TextUtils.isEmpty(value)) {
            return "暂无";
        }
        return value;
    }

    private static String getString(List<ItemModel> itemList) {
        List<AdBidPlatform> notSelect = new ArrayList<>();
        StringBuilder select = new StringBuilder();
        for (ItemModel itemModel : itemList) {
            if (!itemModel.isSelected()) {
                notSelect.add(AdBidPlatform.getByLabel(itemModel.getAdBidPlatform()));
            } else {
                if (!TextUtils.isEmpty(select.toString())) {
                    select.append(",");
                }
                select.append(itemModel.getName());
            }
        }
        if (notSelect.isEmpty()) {
            return "全部";
        } else {
            return select.toString();
        }
    }
}
