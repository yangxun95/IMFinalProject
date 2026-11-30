package com.imfinal.checkin.domain;

import jakarta.persistence.*;

/**
 * 地點（由 #6 地點資料庫維護，這裡只放打卡需要的欄位）。
 * A location (owned by module #6; only the fields check-in needs are here).
 */
@Entity
@Table(name = "locations")
public class Location {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 地點名稱 / Location name */
    @Column(nullable = false)
    private String name;

    /** 活動類別 / Activity category */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActivityCategory category;

    /** 縣市（用於縣市完成度，如「南投 12/30」） / County (for per-county completion) */
    @Column(nullable = false)
    private String county;

    /** 緯度 (WGS84) / Latitude (WGS84) */
    @Column(nullable = false)
    private double latitude;

    /** 經度 (WGS84) / Longitude (WGS84) */
    @Column(nullable = false)
    private double longitude;

    /**
     * 打卡有效半徑（公尺）。山頂可設小、湖泊或長距離路線可設大。
     * Valid check-in radius in meters: small for a summit, large for a lake or long route.
     */
    @Column(nullable = false)
    private int checkInRadiusMeters;

    protected Location() {
        // JPA 需要無參數建構子 / Required by JPA
    }

    public Location(String name, ActivityCategory category, String county,
                    double latitude, double longitude, int checkInRadiusMeters) {
        this.name = name;
        this.category = category;
        this.county = county;
        this.latitude = latitude;
        this.longitude = longitude;
        this.checkInRadiusMeters = checkInRadiusMeters;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public ActivityCategory getCategory() { return category; }
    public String getCounty() { return county; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public int getCheckInRadiusMeters() { return checkInRadiusMeters; }
}
