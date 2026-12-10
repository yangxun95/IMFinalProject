package com.sportmap.app.trip;

/**
 * 一個行程，欄位名稱必須和後端 TripView 的 JSON 一樣。時間是 "2026-12-19T05:00:00" 這種字串。
 * A trip; field names must match the backend TripView JSON. Times are strings like "2026-12-19T05:00:00".
 */
public class Trip {

    public long id;
    public long placeId;
    public String placeName;   // 地點名稱 / Place name
    public String county;      // 縣市 / County
    public String sportType;   // HIKE、WATER、RUN、BIKE
    public String title;       // 行程名稱 / Trip title
    public String startAt;     // 出發時間 / Start time
    public String returnAt;    // 預計下山時間 / Planned return time
    public double distanceKm;
    public int climbM;
    public int restMinutes;
    public Integer durationMinutes;   // 水上活動的活動時間 / Activity minutes for water sports
    public String companions;  // 同行人，用「、」分隔，可能是 null / Companions separated by 、, may be null
    public int gearPacked;
    public int gearTotal;
    public String status;      // PLANNED、ACTIVE、OVERDUE、NOTIFIED、DONE

    public boolean isDone() {
        return "DONE".equals(status);
    }
}
