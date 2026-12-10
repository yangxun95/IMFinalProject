package com.sportmap.trip;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import com.sportmap.place.SportType;

/**
 * 一個行程 / One trip.
 * 對應資料表 trips / Maps to the trips table.
 */
@Entity
@Table(name = "trips")
public class Trip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 行程是誰的（登入完成前都是示範使用者 1）/ Owner (demo user 1 until sign-in exists)
    @Column(nullable = false)
    private Long userId;

    // 去哪個地點（places.id）/ Destination place (places.id)
    @Column(nullable = false)
    private Long placeId;

    // 行程名稱，例如「合歡山主峰 雪季二訪」/ Trip title
    @Column(nullable = false, length = 60)
    private String title;

    // 出發時間 / Start time
    @Column(nullable = false)
    private LocalDateTime startAt;

    // 來回距離（公里）與爬升（公尺）/ Round-trip distance in km and climb in meters
    private double distanceKm;
    private int climbM;

    // 預計休息分鐘數 / Planned rest in minutes
    private int restMinutes;

    // 水上活動自己填的活動時間（分鐘），其他運動是 null / Activity minutes entered for water sports, otherwise null
    private Integer durationMinutes;

    // 預計結束時間＝出發＋依運動估算的時間＋休息，由後端計算 / Planned return = start + estimate for the sport + rest
    @Column(nullable = false)
    private LocalDateTime returnAt;

    // 同行人名字，用「、」分隔 / Companion names separated by 、
    @Column(length = 200)
    private String companions;

    // 裝備：已準備幾項／共幾項 / Gear: items packed / total items
    private int gearPacked;
    private int gearTotal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TripStatus status = TripStatus.PLANNED;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // JPA 需要無參數建構子 / JPA requires a no-arg constructor
    protected Trip() {
    }

    public Trip(Long userId, Long placeId, SportType sport, String title, LocalDateTime startAt, double distanceKm,
                int climbM, int restMinutes, Integer durationMinutes, String companions, int gearPacked, int gearTotal) {
        this.userId = userId;
        this.placeId = placeId;
        this.title = title;
        this.startAt = startAt;
        this.distanceKm = distanceKm;
        this.climbM = climbM;
        this.restMinutes = restMinutes;
        this.durationMinutes = durationMinutes;
        this.companions = companions;
        this.gearPacked = gearPacked;
        this.gearTotal = gearTotal;
        this.returnAt = startAt.plusMinutes(TripTimes.estimateMinutes(sport, distanceKm, climbM, durationMinutes) + restMinutes);
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Long getPlaceId() { return placeId; }
    public String getTitle() { return title; }
    public LocalDateTime getStartAt() { return startAt; }
    public double getDistanceKm() { return distanceKm; }
    public int getClimbM() { return climbM; }
    public int getRestMinutes() { return restMinutes; }
    public Integer getDurationMinutes() { return durationMinutes; }
    public LocalDateTime getReturnAt() { return returnAt; }
    public String getCompanions() { return companions; }
    public int getGearPacked() { return gearPacked; }
    public int getGearTotal() { return gearTotal; }
    public TripStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setStatus(TripStatus status) { this.status = status; }
}
