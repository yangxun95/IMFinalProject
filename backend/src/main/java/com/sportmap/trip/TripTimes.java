package com.sportmap.trip;

/**
 * 預估走路時間，與 App 的 TripPlanActivity.walkingMinutes 公式相同（改一邊就要改另一邊）。
 * 平地每小時 2 km，每爬升 300 m 多加 30 分鐘。
 *
 * Walking-time estimate, the same formula as the app's TripPlanActivity.walkingMinutes (keep both in sync):
 * 2 km per hour on the flat plus 30 minutes per 300 m of climb.
 */
public final class TripTimes {

    private TripTimes() {
    }

    public static int walkingMinutes(double km, int climbM) {
        return (int) Math.round(km / 2.0 * 60 + climbM / 300.0 * 30);
    }
}
