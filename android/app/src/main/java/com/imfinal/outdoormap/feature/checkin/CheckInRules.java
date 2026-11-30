package com.imfinal.outdoormap.feature.checkin;

import com.imfinal.outdoormap.data.AppRepository;
import com.imfinal.outdoormap.model.CheckIn;
import com.imfinal.outdoormap.model.Place;
import com.imfinal.outdoormap.util.GeoUtils;

/**
 * 打卡規則（#8 GPS 打卡、#9 手動打卡）。只有邏輯、沒有畫面，方便測試。
 * Check-in rules (#8 GPS, #9 manual). Logic only, no UI, so it is easy to test.
 */
public final class CheckInRules {

    /** GPS 誤差上限（公尺） / Max allowed GPS error (m) */
    public static final double MAX_ACCURACY_METERS = 100;

    private CheckInRules() {
    }

    /** 打卡結果 / Check-in result */
    public static class Result {
        public final boolean ok;
        public final String message;

        Result(boolean ok, String message) {
            this.ok = ok;
            this.message = message;
        }
    }

    /**
     * #9 手動打卡：日期不可在未來，成功後存成「未驗證」。
     * #9 Manual: date cannot be in the future; saved as "unverified".
     */
    public static Result manual(Place place, long activityTimeMillis, long nowMillis) {
        if (activityTimeMillis > nowMillis) {
            return new Result(false, "失敗：日期不可以在未來");
        }
        AppRepository.get().addCheckIn(place.id, CheckIn.Type.MANUAL, false, activityTimeMillis, null, null);
        return new Result(true, "成功：手動打卡「" + place.name + "」（未驗證，不列入排行榜）");
    }

    /**
     * #8 GPS 打卡：依序檢查 (1) 模擬定位 (2) GPS 誤差 (3) 距離，全部通過才存成「已驗證」。
     * #8 GPS: checks (1) mock location (2) GPS error (3) distance; saved as "verified" only if all pass.
     */
    public static Result gps(Place place, double myLat, double myLng, double accuracyMeters,
                             boolean isMock, long nowMillis) {
        // 檢查 1：用假 GPS App 作弊 / Check 1: fake-GPS app
        if (isMock) {
            return new Result(false, "失敗：偵測到模擬定位，請關閉假 GPS App");
        }
        // 檢查 2：GPS 太不準 / Check 2: GPS too inaccurate
        if (accuracyMeters > MAX_ACCURACY_METERS) {
            return new Result(false, String.format(java.util.Locale.TAIWAN,
                    "失敗：GPS 訊號太差（誤差 %.0f 公尺，需 ≤ %.0f）", accuracyMeters, MAX_ACCURACY_METERS));
        }
        // 檢查 3：不在地點範圍內 / Check 3: outside the place radius
        double d = GeoUtils.distanceMeters(myLat, myLng, place.latitude, place.longitude);
        if (d > place.checkInRadiusMeters) {
            return new Result(false, "失敗：離「" + place.name + "」還有 " + GeoUtils.format(d)
                    + "（需在 " + place.checkInRadiusMeters + " 公尺內）");
        }
        AppRepository.get().addCheckIn(place.id, CheckIn.Type.GPS, true, nowMillis, d, null);
        return new Result(true, "成功：GPS 打卡「" + place.name + "」，距離 " + GeoUtils.format(d) + "，已驗證！");
    }
}
