package com.imfinal.checkin.web.dto;

import com.imfinal.checkin.domain.ActivityCategory;
import com.imfinal.checkin.domain.CheckIn;
import com.imfinal.checkin.domain.CheckInType;

import java.time.Instant;

/**
 * 回傳給前端的打卡資料。
 * Check-in data returned to the app.
 */
public record CheckInResponse(
        Long id,
        Long locationId,
        String locationName,
        ActivityCategory category,
        CheckInType type,
        boolean verified,
        Instant activityTime,
        Double distanceMeters,
        String note
) {
    /** 由 Entity 轉換 / Convert from entity */
    public static CheckInResponse from(CheckIn c) {
        return new CheckInResponse(
                c.getId(),
                c.getLocation().getId(),
                c.getLocation().getName(),
                c.getLocation().getCategory(),
                c.getType(),
                c.isVerified(),
                c.getActivityTime(),
                c.getDistanceMeters(),
                c.getNote());
    }
}
