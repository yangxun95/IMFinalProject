package com.imfinal.checkin.service;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 打卡驗證規則的參數，可在 application.properties 調整，方便實測後校正。
 * Tunable parameters of the check-in rules (set in application.properties, calibrate after field tests).
 *
 * @param maxGpsAccuracyMeters   GPS 精度上限，超過即拒絕 / Reject when reported accuracy is worse than this
 * @param accuracyAllowanceMeters 允許額外加到半徑上的 GPS 誤差上限 / Max GPS error added on top of the radius
 * @param maxClockSkewSeconds    手機時間與伺服器時間可容許的差距 / Allowed gap between phone and server clock
 * @param cooldownHours          同地點兩次 GPS 打卡的最短間隔 / Min hours between GPS check-ins at one location
 * @param maxTravelSpeedKmh      兩次打卡間的合理最高移動速度 / Max plausible speed between two check-ins
 */
@ConfigurationProperties(prefix = "checkin")
public record CheckInProperties(
        double maxGpsAccuracyMeters,
        double accuracyAllowanceMeters,
        long maxClockSkewSeconds,
        long cooldownHours,
        double maxTravelSpeedKmh
) {
}
