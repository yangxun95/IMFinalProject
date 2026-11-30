package com.imfinal.outdoormap.model;

/**
 * 【共用】一個戶外地點（山、步道、自行車道、跑步路線、水域）。
 * 取名 Place 而不是 Location，是為了避免和 Android 內建的 android.location.Location 撞名。
 *
 * [SHARED] An outdoor place (mountain, trail, bike path, running route, water spot).
 * Named Place instead of Location to avoid clashing with Android's android.location.Location.
 */
public class Place {

    public final long id;                    // 地點編號 / Place ID
    public final String name;                // 地點名稱 / Name
    public final ActivityCategory category;  // 活動類別 / Category
    public final String county;              // 縣市（縣市完成度用） / County (for per-county completion)
    public final double latitude;            // 緯度 WGS84 / Latitude
    public final double longitude;           // 經度 WGS84 / Longitude
    public final int checkInRadiusMeters;    // 打卡有效半徑（公尺） / Valid check-in radius (m)

    public Place(long id, String name, ActivityCategory category, String county,
                 double latitude, double longitude, int checkInRadiusMeters) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.county = county;
        this.latitude = latitude;
        this.longitude = longitude;
        this.checkInRadiusMeters = checkInRadiusMeters;
    }
}
