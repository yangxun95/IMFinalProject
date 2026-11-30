package com.imfinal.checkin.service;

import com.imfinal.checkin.domain.CheckIn;
import com.imfinal.checkin.domain.CheckInType;
import com.imfinal.checkin.domain.Location;
import com.imfinal.checkin.repository.CheckInRepository;
import com.imfinal.checkin.repository.LocationRepository;
import com.imfinal.checkin.util.GeoUtils;
import com.imfinal.checkin.web.dto.GpsCheckInRequest;
import com.imfinal.checkin.web.dto.ManualCheckInRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

/**
 * 打卡核心邏輯：#9 手動打卡與 #8 GPS 打卡。
 * Core check-in logic: #9 manual check-in and #8 GPS check-in.
 */
@Service
public class CheckInService {

    /** 以台灣時區判斷「同一天」 / "Same day" is judged in Taiwan time */
    private static final ZoneId TAIWAN = ZoneId.of("Asia/Taipei");

    private final CheckInRepository checkInRepository;
    private final LocationRepository locationRepository;
    private final CheckInProperties props;
    private final Clock clock;

    public CheckInService(CheckInRepository checkInRepository,
                          LocationRepository locationRepository,
                          CheckInProperties props,
                          Clock clock) {
        this.checkInRepository = checkInRepository;
        this.locationRepository = locationRepository;
        this.props = props;
        this.clock = clock;
    }

    // ------------------------------------------------------------------
    // #9 手動打卡 / Manual check-in
    // ------------------------------------------------------------------

    /**
     * 手動打卡：使用者選擇地點並填寫活動時間（可補登過去的活動）。
     * 不做位置驗證，因此一律標記為「未驗證」，不列入排行榜。
     *
     * Manual check-in: the user picks a location and the activity time (past activities allowed).
     * No location proof, so it is always stored as unverified and excluded from leaderboards.
     */
    @Transactional
    public CheckIn manualCheckIn(Long userId, ManualCheckInRequest req) {
        Location location = findLocation(req.locationId());
        Instant now = clock.instant();

        // 未填時間就當作現在 / Default to now when no time is given
        Instant activityTime = req.activityTime() != null ? req.activityTime() : now;

        // 規則 1：活動時間不可在未來（容許手機時鐘些微誤差）
        // Rule 1: activity time cannot be in the future (small clock skew allowed)
        if (activityTime.isAfter(now.plusSeconds(props.maxClockSkewSeconds()))) {
            throw new CheckInRejectedException(RejectReason.FUTURE_TIME,
                    "活動時間不可晚於現在 / Activity time cannot be in the future");
        }

        // 規則 2：同一天同地點只能手動補登一次，避免灌數量
        // Rule 2: one manual entry per location per day, to prevent padding counts
        LocalDate day = activityTime.atZone(TAIWAN).toLocalDate();
        Instant dayStart = day.atStartOfDay(TAIWAN).toInstant();
        Instant dayEnd = day.plusDays(1).atStartOfDay(TAIWAN).toInstant().minusNanos(1);
        if (checkInRepository.existsByUserIdAndLocationIdAndTypeAndActivityTimeBetween(
                userId, location.getId(), CheckInType.MANUAL, dayStart, dayEnd)) {
            throw new CheckInRejectedException(RejectReason.DUPLICATE_MANUAL,
                    "這天已經補登過此地點 / Already added this location for that day");
        }

        return checkInRepository.save(CheckIn.manual(userId, location, activityTime, req.note()));
    }

    // ------------------------------------------------------------------
    // #8 GPS 打卡 / GPS check-in
    // ------------------------------------------------------------------

    /**
     * GPS 打卡：依序檢查以下規則，任一條不通過就拒絕，全部通過才存成「已驗證」。
     * GPS check-in: checks the rules below in order; any failure rejects it, otherwise stored as verified.
     *
     * 1. 模擬定位 / Mock location
     * 2. GPS 精度 / GPS accuracy
     * 3. 定位時間是否新鮮 / Fix timestamp freshness
     * 4. 距離是否在半徑內 / Distance within radius
     * 5. 冷卻時間 / Cooldown
     * 6. 瞬移偵測 / Impossible-travel detection
     */
    @Transactional
    public CheckIn gpsCheckIn(Long userId, GpsCheckInRequest req) {
        Location location = findLocation(req.locationId());
        Instant now = clock.instant();

        // 規則 1：Android 可回報定位是否為模擬（Location.isMock()），是就直接拒絕
        // Rule 1: Android reports whether a fix is mocked (Location.isMock()); reject if so
        if (Boolean.TRUE.equals(req.mockLocation())) {
            throw new CheckInRejectedException(RejectReason.MOCK_LOCATION,
                    "偵測到模擬定位，請關閉後再試 / Mock location detected, please disable it");
        }

        // 規則 2：精度太差（例如室內或山谷）時無法判斷是否在現場
        // Rule 2: with poor accuracy (indoors, valleys) we cannot tell if the user is on site
        if (req.accuracyMeters() > props.maxGpsAccuracyMeters()) {
            throw new CheckInRejectedException(RejectReason.LOW_ACCURACY,
                    String.format("GPS 精度 %.0f 公尺，需小於 %.0f 公尺，請到空曠處再試 / "
                                    + "GPS accuracy %.0f m, must be under %.0f m; try in an open area",
                            req.accuracyMeters(), props.maxGpsAccuracyMeters(),
                            req.accuracyMeters(), props.maxGpsAccuracyMeters()));
        }

        // 規則 3：定位時間要接近伺服器時間，防止把舊的定位資料重送
        // Rule 3: fix time must be close to server time, to block replaying an old fix
        Instant fixTime = req.fixTime() != null ? req.fixTime() : now;
        if (Duration.between(fixTime, now).abs().getSeconds() > props.maxClockSkewSeconds()) {
            throw new CheckInRejectedException(RejectReason.STALE_TIMESTAMP,
                    "定位資料過舊，請重新定位 / Location fix is too old, please refresh");
        }

        // 規則 4：距離 ≤ 地點半徑 + GPS 誤差（誤差有上限，避免精度差時範圍被放太大）
        // Rule 4: distance ≤ radius + GPS error (capped, so poor accuracy cannot inflate the area too much)
        double distance = GeoUtils.distanceMeters(
                req.latitude(), req.longitude(), location.getLatitude(), location.getLongitude());
        double allowed = location.getCheckInRadiusMeters()
                + Math.min(req.accuracyMeters(), props.accuracyAllowanceMeters());
        if (distance > allowed) {
            throw new CheckInRejectedException(RejectReason.TOO_FAR,
                    String.format("距離「%s」還有 %.0f 公尺（需在 %.0f 公尺內） / "
                                    + "%.0f m away from %s (must be within %.0f m)",
                            location.getName(), distance, allowed,
                            distance, location.getName(), allowed));
        }

        // 規則 5：同地點在冷卻時間內不能重複 GPS 打卡
        // Rule 5: no repeated GPS check-in at the same location within the cooldown
        Instant cooldownStart = fixTime.minus(Duration.ofHours(props.cooldownHours()));
        if (checkInRepository.existsByUserIdAndLocationIdAndTypeAndActivityTimeAfter(
                userId, location.getId(), CheckInType.GPS, cooldownStart)) {
            throw new CheckInRejectedException(RejectReason.COOLDOWN,
                    String.format("%d 小時內已在此打卡過 / Already checked in here within %d hours",
                            props.cooldownHours(), props.cooldownHours()));
        }

        // 規則 6：和上一筆 GPS 打卡比較，換算速度超過上限就視為瞬移
        // Rule 6: compare with the previous GPS check-in; above the max speed counts as teleporting
        checkInRepository.findFirstByUserIdAndTypeOrderByActivityTimeDesc(userId, CheckInType.GPS)
                .ifPresent(prev -> checkTravelSpeed(prev, req.latitude(), req.longitude(), fixTime));

        return checkInRepository.save(CheckIn.gps(userId, location, req.latitude(), req.longitude(),
                req.accuracyMeters(), distance, fixTime, req.note()));
    }

    // ------------------------------------------------------------------
    // 查詢 / Queries
    // ------------------------------------------------------------------

    /** 使用者的打卡紀錄 / A user's check-in history */
    @Transactional(readOnly = true)
    public List<CheckIn> history(Long userId) {
        return checkInRepository.findByUserIdOrderByActivityTimeDesc(userId);
    }

    /** 已點亮的地點 ID，地圖把這些 pin 從灰色改成分類色 / Visited location IDs; the map colors these pins */
    @Transactional(readOnly = true)
    public List<Long> visitedLocationIds(Long userId) {
        return checkInRepository.findVisitedLocationIds(userId);
    }

    // ------------------------------------------------------------------
    // 內部工具 / Helpers
    // ------------------------------------------------------------------

    private Location findLocation(Long locationId) {
        return locationRepository.findById(locationId)
                .orElseThrow(() -> new NotFoundException("找不到地點 / Location not found: " + locationId));
    }

    /**
     * 計算兩次打卡之間的平均速度。上限預設 400 km/h：高鐵約 300 km/h 要放行，
     * 但台北到墾丁 10 分鐘這種就會被擋下。（離島航班可能誤判，屬已知限制）
     *
     * Average speed between two check-ins. Default cap 400 km/h: HSR (~300 km/h) passes,
     * but Taipei to Kenting in 10 minutes is blocked. (Outlying-island flights may be misjudged; known limit.)
     */
    private void checkTravelSpeed(CheckIn prev, double lat, double lng, Instant fixTime) {
        double km = GeoUtils.distanceMeters(prev.getUserLatitude(), prev.getUserLongitude(), lat, lng) / 1000.0;
        double hours = Duration.between(prev.getActivityTime(), fixTime).toMillis() / 3_600_000.0;
        if (km < 1.0) {
            return; // 很近就不判斷，避免時間差極小時除出天文數字 / Skip tiny moves to avoid huge speeds from tiny time gaps
        }
        double speedKmh = hours > 0 ? km / hours : Double.POSITIVE_INFINITY;
        if (speedKmh > props.maxTravelSpeedKmh()) {
            throw new CheckInRejectedException(RejectReason.IMPOSSIBLE_TRAVEL,
                    String.format("與上次打卡相距 %.1f 公里，移動速度不合理 / "
                            + "%.1f km from your last check-in, implausible travel speed", km, km));
        }
    }
}
