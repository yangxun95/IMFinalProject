package com.imfinal.outdoormap.util;

/**
 * 【共用】地理計算工具。
 * [SHARED] Geographic helpers.
 */
public final class GeoUtils {

    private static final double EARTH_RADIUS_METERS = 6_371_000;

    private GeoUtils() {
    }

    /**
     * Haversine 公式：計算兩點間距離（公尺）。
     * Haversine formula: distance between two points in meters.
     */
    public static double distanceMeters(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return EARTH_RADIUS_METERS * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    /** 距離轉成好讀的文字，例如「20 公尺」「184.4 公里」 / Human-friendly distance text */
    public static String format(double meters) {
        return meters >= 1000
                ? String.format(java.util.Locale.TAIWAN, "%.1f 公里", meters / 1000)
                : String.format(java.util.Locale.TAIWAN, "%.0f 公尺", meters);
    }
}
