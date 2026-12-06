package com.sportmap.app.common.demo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.sportmap.app.common.model.Place;

/**
 * 示範資料：後端功能還沒做好前，畫面先用這些資料顯示。
 * 負責人做好後端 API 後，把用到這裡的地方換成呼叫 API。
 *
 * Demo data shown until the real backend APIs exist.
 * Owners replace each use of this class with an API call once their backend is ready.
 */
public final class DemoData {

    private DemoData() {
    }

    /**
     * 已點亮的地點名稱（工作包 D 打卡完成前先用這份）。
     * Names of lit places, used until work package D's check-in API exists.
     */
    public static final Set<String> LIT_PLACES = new HashSet<>(Arrays.asList(
            "合歡山主峰", "七星山", "大佳河濱路跑", "日月潭環湖", "太魯閣峽谷"));

    /**
     * 連不到後端時的地點清單，內容與後端 PlaceSeeder 相同。
     * Fallback places when the backend is unreachable; same as the backend PlaceSeeder.
     */
    public static List<Place> places() {
        List<Place> list = new ArrayList<>();
        add(list, 1, "合歡山主峰", "南投縣", "HIKE", 24.14, 121.27);
        add(list, 2, "玉山主峰", "南投縣", "HIKE", 23.47, 120.96);
        add(list, 3, "雪山主峰", "台中市", "HIKE", 24.38, 121.23);
        add(list, 4, "七星山", "台北市", "HIKE", 25.17, 121.55);
        add(list, 5, "小琉球浮潛", "屏東縣", "WATER", 22.34, 120.37);
        add(list, 6, "墾丁南灣", "屏東縣", "WATER", 22.00, 120.76);
        add(list, 7, "龜山島海泳", "宜蘭縣", "WATER", 24.84, 121.90);
        add(list, 8, "大佳河濱路跑", "台北市", "RUN", 25.06, 121.42);
        add(list, 9, "台南古都馬拉松", "台南市", "RUN", 23.00, 120.20);
        add(list, 10, "日月潭環湖", "南投縣", "BIKE", 23.86, 120.91);
        add(list, 11, "太魯閣峽谷", "花蓮縣", "BIKE", 24.17, 121.55);
        add(list, 12, "花東縱谷", "台東縣", "BIKE", 23.15, 121.22);
        return list;
    }

    private static void add(List<Place> list, long id, String name, String county, String sport, double lat, double lng) {
        Place p = new Place();
        p.id = id;
        p.name = name;
        p.county = county;
        p.sportType = sport;
        p.latitude = lat;
        p.longitude = lng;
        list.add(p);
    }

    /**
     * 好友與各自的頭像顏色（社群、排行榜、揪團共用）。
     * Friends and their avatar colors, shared by the feed, leaderboard and group-ups.
     */
    public static final String[] FRIENDS = {"阿哲", "小美", "大熊", "我", "小安", "阿凱", "Mia", "老王"};

    public static int avatarColor(String name) {
        switch (name) {
            case "阿哲": return 0xFF8E5BB5;
            case "小美": return 0xFF2F6DA8;
            case "大熊": return 0xFFA85F32;
            case "我": return 0xFF2F5D3A;
            case "小安": return 0xFF5E6658;
            case "阿凱": return 0xFFD07A34;
            case "Mia": return 0xFF6E3FA0;
            default: return 0xFF2E8540;
        }
    }
}
