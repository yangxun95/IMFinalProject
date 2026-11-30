package com.imfinal.outdoormap.data;

import com.imfinal.outdoormap.model.ActivityCategory;
import com.imfinal.outdoormap.model.CheckIn;
import com.imfinal.outdoormap.model.Place;
import com.imfinal.outdoormap.model.User;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 【共用】全 App 唯一的資料來源。所有分頁都從這裡拿資料、存資料。
 * 目前資料放在記憶體（App 關掉就消失），之後後端與資料庫完成時，只要改這個類別，
 * 其他人的畫面程式都不用動。
 *
 * [SHARED] The single data source for the whole app. Every tab reads and writes data here.
 * Data lives in memory for now (lost when the app closes). When the backend and database are ready,
 * only this class changes; nobody else's screen code has to.
 *
 * 用法 Usage:  AppRepository repo = AppRepository.get();
 */
public final class AppRepository {

    private static final AppRepository INSTANCE = new AppRepository();

    /** 取得唯一的資料庫物件 / Get the single instance */
    public static AppRepository get() {
        return INSTANCE;
    }

    private final List<Place> places = new ArrayList<>();
    private final List<CheckIn> checkIns = new ArrayList<>();
    private final User currentUser = new User(1, "測試使用者");
    private long nextCheckInId = 1;

    private AppRepository() {
        // 範例地點（座標為近似值，正式資料由 #6 地點資料庫提供）
        // Sample places (approximate coordinates; real data comes from module #6)
        places.add(new Place(1, "玉山主峰", ActivityCategory.HIKING, "南投縣", 23.4700, 120.9573, 50));
        places.add(new Place(2, "象山步道", ActivityCategory.HIKING, "臺北市", 25.0272, 121.5707, 150));
        places.add(new Place(3, "合歡山主峰", ActivityCategory.HIKING, "南投縣", 24.1417, 121.2722, 50));
        places.add(new Place(4, "高雄愛河", ActivityCategory.RUNNING, "高雄市", 22.6240, 120.2870, 300));
        places.add(new Place(5, "日月潭環湖", ActivityCategory.CYCLING, "南投縣", 23.8546, 120.8996, 200));
        places.add(new Place(6, "墾丁南灣", ActivityCategory.WATER, "屏東縣", 21.9590, 120.7640, 300));
    }

    // ---------------- 使用者 User ----------------

    /** 目前登入的使用者 / The logged-in user */
    public User getCurrentUser() {
        return currentUser;
    }

    // ---------------- 地點 Places ----------------

    /** 所有地點（唯讀） / All places (read-only) */
    public List<Place> getPlaces() {
        return Collections.unmodifiableList(places);
    }

    /** 依編號找地點，找不到回傳 null / Find a place by ID, or null */
    public Place findPlace(long placeId) {
        for (Place p : places) {
            if (p.id == placeId) return p;
        }
        return null;
    }

    // ---------------- 打卡 Check-ins ----------------

    /**
     * 新增一筆打卡（只存資料，不做驗證；驗證規則在 feature/checkin/CheckInRules）。
     * Add a check-in (stores only; validation lives in feature/checkin/CheckInRules).
     */
    public CheckIn addCheckIn(long placeId, CheckIn.Type type, boolean verified,
                              long activityTimeMillis, Double distanceMeters, String note) {
        CheckIn c = new CheckIn(nextCheckInId++, currentUser.id, placeId, type, verified,
                activityTimeMillis, distanceMeters, note);
        checkIns.add(c);
        return c;
    }

    /** 目前使用者的打卡紀錄，新的在前 / Current user's check-ins, newest first */
    public List<CheckIn> getMyCheckIns() {
        List<CheckIn> mine = new ArrayList<>();
        for (CheckIn c : checkIns) {
            if (c.userId == currentUser.id) mine.add(c);
        }
        mine.sort((a, b) -> Long.compare(b.activityTimeMillis, a.activityTimeMillis));
        return mine;
    }

    /** 某地點是否去過（地圖 pin 灰色或彩色） / Visited? (gray or colored pin) */
    public boolean isVisited(long placeId) {
        return getVisitedPlaceIds().contains(placeId);
    }

    /** 去過的地點編號 / IDs of visited places */
    public Set<Long> getVisitedPlaceIds() {
        Set<Long> ids = new HashSet<>();
        for (CheckIn c : getMyCheckIns()) ids.add(c.placeId);
        return ids;
    }
}
