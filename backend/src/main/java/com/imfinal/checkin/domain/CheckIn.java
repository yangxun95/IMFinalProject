package com.imfinal.checkin.domain;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * 一筆打卡紀錄。同一地點可多次造訪，每次都是獨立的一筆。
 * One check-in record. A location can be visited many times; each visit is its own row.
 */
@Entity
@Table(name = "check_ins", indexes = {
        @Index(name = "idx_checkin_user", columnList = "userId"),
        @Index(name = "idx_checkin_user_location", columnList = "userId,location_id")
})
public class CheckIn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 使用者 ID（由 #1 會員模組提供） / User ID (provided by member module #1) */
    @Column(nullable = false)
    private Long userId;

    /** 打卡地點 / Checked-in location */
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "location_id")
    private Location location;

    /** 打卡方式 / Check-in type */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CheckInType type;

    /**
     * 是否已驗證。只有 GPS 驗證通過才為 true；排行榜只計算 verified = true 的紀錄。
     * Whether verified. Only true for passed GPS checks; leaderboards count verified rows only.
     */
    @Column(nullable = false)
    private boolean verified;

    /** 活動實際發生時間（手動補登時可以是過去） / When the activity actually happened (may be in the past for manual) */
    @Column(nullable = false)
    private Instant activityTime;

    /** 紀錄建立時間 / When this record was created */
    @Column(nullable = false)
    private Instant createdAt;

    /** GPS 打卡時使用者的座標；手動打卡為 null / User coordinates for GPS check-in; null for manual */
    private Double userLatitude;
    private Double userLongitude;

    /** GPS 精度（公尺） / GPS accuracy in meters */
    private Double gpsAccuracyMeters;

    /** 使用者與地點中心的距離（公尺） / Distance from user to location center in meters */
    private Double distanceMeters;

    /** 心得備註 / Personal note */
    @Column(length = 500)
    private String note;

    protected CheckIn() {
        // JPA 需要無參數建構子 / Required by JPA
    }

    /** 建立手動打卡 / Create a manual check-in */
    public static CheckIn manual(Long userId, Location location, Instant activityTime, String note) {
        CheckIn c = new CheckIn();
        c.userId = userId;
        c.location = location;
        c.type = CheckInType.MANUAL;
        c.verified = false;           // 手動打卡一律標記為未驗證 / Manual is always unverified
        c.activityTime = activityTime;
        c.createdAt = Instant.now();
        c.note = note;
        return c;
    }

    /** 建立 GPS 打卡（呼叫前必須已通過驗證） / Create a GPS check-in (must already be validated) */
    public static CheckIn gps(Long userId, Location location, double lat, double lng,
                              double accuracy, double distance, Instant time, String note) {
        CheckIn c = new CheckIn();
        c.userId = userId;
        c.location = location;
        c.type = CheckInType.GPS;
        c.verified = true;
        c.activityTime = time;
        c.createdAt = time;
        c.userLatitude = lat;
        c.userLongitude = lng;
        c.gpsAccuracyMeters = accuracy;
        c.distanceMeters = distance;
        c.note = note;
        return c;
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Location getLocation() { return location; }
    public CheckInType getType() { return type; }
    public boolean isVerified() { return verified; }
    public Instant getActivityTime() { return activityTime; }
    public Instant getCreatedAt() { return createdAt; }
    public Double getUserLatitude() { return userLatitude; }
    public Double getUserLongitude() { return userLongitude; }
    public Double getGpsAccuracyMeters() { return gpsAccuracyMeters; }
    public Double getDistanceMeters() { return distanceMeters; }
    public String getNote() { return note; }
}
