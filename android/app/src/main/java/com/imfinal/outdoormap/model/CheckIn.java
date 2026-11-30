package com.imfinal.outdoormap.model;

/**
 * 【共用】一筆打卡紀錄。同一地點可以去很多次，每次都是新的一筆。
 * [SHARED] One check-in record. A place can be visited many times; each visit is a new record.
 */
public class CheckIn {

    /** 打卡方式 / How the check-in was made */
    public enum Type {
        MANUAL,  // #9 手動打卡（未驗證） / Manual (unverified)
        GPS      // #8 GPS 打卡（已驗證） / GPS (verified)
    }

    public final long id;                // 紀錄編號 / Record ID
    public final long userId;            // 誰打的卡 / Who checked in
    public final long placeId;           // 哪個地點 / Which place
    public final Type type;              // 打卡方式 / Check-in type
    public final boolean verified;       // 是否已驗證（排行榜只算 true） / Verified? (leaderboards count true only)
    public final long activityTimeMillis;// 活動時間（毫秒） / Activity time (epoch millis)
    public final Double distanceMeters;  // GPS 打卡時與地點的距離；手動為 null / Distance for GPS; null for manual
    public final String note;            // 心得 / Note

    public CheckIn(long id, long userId, long placeId, Type type, boolean verified,
                   long activityTimeMillis, Double distanceMeters, String note) {
        this.id = id;
        this.userId = userId;
        this.placeId = placeId;
        this.type = type;
        this.verified = verified;
        this.activityTimeMillis = activityTimeMillis;
        this.distanceMeters = distanceMeters;
        this.note = note;
    }
}
