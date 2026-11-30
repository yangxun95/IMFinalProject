package com.imfinal.outdoormap.model;

/**
 * 【共用】四大活動類別。修改前請先在群組討論。
 * [SHARED] The four activity categories. Discuss in the group before changing.
 */
public enum ActivityCategory {
    HIKING("登山"),    // 登山步道 / Hiking trail
    RUNNING("路跑"),   // 路跑 / Running
    WATER("水上"),     // 水上運動 / Water sports
    CYCLING("自行車"); // 自行車 / Cycling

    /** 畫面上顯示的中文名稱 / Chinese label shown on screen */
    public final String label;

    ActivityCategory(String label) {
        this.label = label;
    }
}
