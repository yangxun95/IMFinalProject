package com.imfinal.checkin.util;

/**
 * 地理計算工具。
 * Geographic calculation helpers.
 */
public final class GeoUtils {

    /** 地球平均半徑（公尺） / Mean Earth radius in meters */
    private static final double EARTH_RADIUS_METERS = 6_371_008.8;

    private GeoUtils() {
        // 工具類別不可實例化 / Utility class, no instances
    }

    /**
     * 以 Haversine 公式計算兩點間的大圓距離（公尺）。
     * 在台灣的尺度下誤差遠小於手機 GPS 本身的誤差（約 5–20 公尺），足夠打卡判斷使用。
     *
     * Great-circle distance between two points using the Haversine formula, in meters.
     * At Taiwan's scale its error is far below phone GPS error (~5–20 m), good enough for check-in.
     */
    public static double distanceMeters(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_METERS * c;
    }
}
