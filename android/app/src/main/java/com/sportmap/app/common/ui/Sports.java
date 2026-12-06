package com.sportmap.app.common.ui;

import com.sportmap.app.R;

/**
 * 四種運動的中文名稱與固定配色（順序：登山、水上、路跑、自行車）。
 * Labels and fixed colors for the four sports (order: hike, water, run, bike).
 */
public final class Sports {

    // 固定順序，篩選按鈕和圖表都照這個順序 / Fixed order used by filters and charts
    public static final String[] ORDER = {"HIKE", "WATER", "RUN", "BIKE"};

    private Sports() {
    }

    // 運動代碼 → 中文 / Sport code to Chinese label
    public static String label(String sportType) {
        switch (sportType) {
            case "HIKE": return "登山";
            case "WATER": return "水上";
            case "RUN": return "路跑";
            case "BIKE": return "自行車";
            default: return sportType;
        }
    }

    // 運動代碼 → 顏色資源 / Sport code to color resource
    public static int color(String sportType) {
        switch (sportType) {
            case "HIKE": return R.color.sport_hike;
            case "WATER": return R.color.sport_water;
            case "RUN": return R.color.sport_run;
            case "BIKE": return R.color.sport_bike;
            default: return R.color.text_secondary;
        }
    }
}
