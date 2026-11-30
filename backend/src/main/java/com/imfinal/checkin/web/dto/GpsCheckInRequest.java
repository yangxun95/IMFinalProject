package com.imfinal.checkin.web.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.time.Instant;

/**
 * GPS 打卡請求，欄位直接對應 Android 的 android.location.Location。
 * GPS check-in request; fields map directly to Android's android.location.Location.
 *
 * @param locationId     要打卡的地點 / Target location
 * @param latitude       Location.getLatitude()
 * @param longitude      Location.getLongitude()
 * @param accuracyMeters Location.getAccuracy()
 * @param fixTime        Location.getTime() 轉成 ISO-8601 / Location.getTime() as ISO-8601
 * @param mockLocation   Location.isMock()（Android 12+） / Location.isMock() (Android 12+)
 * @param note           心得 / Note
 */
public record GpsCheckInRequest(
        @NotNull Long locationId,
        @NotNull @DecimalMin("-90") @DecimalMax("90") Double latitude,
        @NotNull @DecimalMin("-180") @DecimalMax("180") Double longitude,
        @NotNull @PositiveOrZero Double accuracyMeters,
        Instant fixTime,
        Boolean mockLocation,
        @Size(max = 500) String note
) {
}
