package com.imfinal.checkin.web.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

/**
 * 手動打卡請求。
 * Manual check-in request.
 *
 * @param locationId   地點 ID / Location ID
 * @param activityTime 活動時間，可為過去；不填表示現在 / Activity time, may be in the past; null means now
 * @param note         心得 / Note
 */
public record ManualCheckInRequest(
        @NotNull Long locationId,
        Instant activityTime,
        @Size(max = 500) String note
) {
}
