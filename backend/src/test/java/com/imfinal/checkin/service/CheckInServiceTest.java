package com.imfinal.checkin.service;

import com.imfinal.checkin.domain.CheckIn;
import com.imfinal.checkin.domain.CheckInType;
import com.imfinal.checkin.web.dto.GpsCheckInRequest;
import com.imfinal.checkin.web.dto.ManualCheckInRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 打卡規則整合測試（使用 H2 與 data.sql 的範例地點）。
 * Integration tests for check-in rules (H2 + sample locations from data.sql).
 *
 * 地點 ID / Location IDs: 1 玉山, 2 象山, 3 合歡山, 4 大佳河濱, 5 日月潭向山, 6 墾丁南灣
 */
@SpringBootTest
class CheckInServiceTest {

    // 範例地點座標 / Sample coordinates
    private static final long YUSHAN = 1L, XIANGSHAN_HIKE = 2L, KENTING = 6L;
    private static final double YUSHAN_LAT = 23.4700, YUSHAN_LNG = 120.9573;
    private static final double KENTING_LAT = 21.9590, KENTING_LNG = 120.7640;

    /** 每個測試用不同使用者，避免互相影響 / A fresh user per test so tests don't interfere */
    private static final AtomicLong USER_SEQ = new AtomicLong(1000);

    @TestConfiguration
    static class ClockConfig {
        @Bean
        @Primary
        MutableClock testClock() {
            return new MutableClock(Instant.parse("2026-11-30T02:00:00Z"));
        }
    }

    @Autowired CheckInService service;
    @Autowired MutableClock clock;

    private long newUser() {
        return USER_SEQ.incrementAndGet();
    }

    private GpsCheckInRequest gps(long locationId, double lat, double lng, double accuracy) {
        return new GpsCheckInRequest(locationId, lat, lng, accuracy, clock.instant(), false, null);
    }

    // ---------------- #9 手動打卡 / Manual ----------------

    @Test
    void manualCheckInIsSavedAsUnverified() {
        long user = newUser();
        CheckIn c = service.manualCheckIn(user,
                new ManualCheckInRequest(YUSHAN, Instant.parse("2025-10-10T00:00:00Z"), "去年登頂"));

        assertThat(c.getType()).isEqualTo(CheckInType.MANUAL);
        assertThat(c.isVerified()).isFalse();
        assertThat(service.visitedLocationIds(user)).containsExactly(YUSHAN);
    }

    @Test
    void manualCheckInInTheFutureIsRejected() {
        Instant future = clock.instant().plus(Duration.ofDays(1));
        assertThatThrownBy(() -> service.manualCheckIn(newUser(),
                new ManualCheckInRequest(YUSHAN, future, null)))
                .isInstanceOf(CheckInRejectedException.class)
                .extracting("reason").isEqualTo(RejectReason.FUTURE_TIME);
    }

    @Test
    void sameDayDuplicateManualIsRejectedButAnotherDayIsFine() {
        long user = newUser();
        service.manualCheckIn(user, new ManualCheckInRequest(YUSHAN, Instant.parse("2025-10-10T01:00:00Z"), null));

        assertThatThrownBy(() -> service.manualCheckIn(user,
                new ManualCheckInRequest(YUSHAN, Instant.parse("2025-10-10T05:00:00Z"), null)))
                .extracting("reason").isEqualTo(RejectReason.DUPLICATE_MANUAL);

        // 隔天再去一次是合理的 / Going again the next day is fine
        service.manualCheckIn(user, new ManualCheckInRequest(YUSHAN, Instant.parse("2025-10-11T01:00:00Z"), null));
        assertThat(service.history(user)).hasSize(2);
    }

    @Test
    void unknownLocationThrowsNotFound() {
        assertThatThrownBy(() -> service.manualCheckIn(newUser(), new ManualCheckInRequest(999L, null, null)))
                .isInstanceOf(NotFoundException.class);
    }

    // ---------------- #8 GPS 打卡 / GPS ----------------

    @Test
    void gpsCheckInOnSiteIsVerified() {
        // 離玉山主峰約 20 公尺 / About 20 m from the Yushan summit
        CheckIn c = service.gpsCheckIn(newUser(), gps(YUSHAN, YUSHAN_LAT + 0.00018, YUSHAN_LNG, 10));

        assertThat(c.isVerified()).isTrue();
        assertThat(c.getDistanceMeters()).isBetween(15.0, 25.0);
    }

    @Test
    void gpsTooFarIsRejected() {
        // 離玉山主峰約 1.1 公里 / About 1.1 km away
        assertThatThrownBy(() -> service.gpsCheckIn(newUser(), gps(YUSHAN, YUSHAN_LAT + 0.01, YUSHAN_LNG, 10)))
                .extracting("reason").isEqualTo(RejectReason.TOO_FAR);
    }

    @Test
    void gpsAccuracyAllowanceIsCapped() {
        // 半徑 50 m，距離約 89 m，精度 80 m：允許範圍只到 50 + 30 = 80 m，所以拒絕
        // Radius 50 m, ~89 m away, accuracy 80 m: allowance capped at 50 + 30 = 80 m, so rejected
        assertThatThrownBy(() -> service.gpsCheckIn(newUser(), gps(YUSHAN, YUSHAN_LAT + 0.0008, YUSHAN_LNG, 80)))
                .extracting("reason").isEqualTo(RejectReason.TOO_FAR);
    }

    @Test
    void mockLocationIsRejected() {
        GpsCheckInRequest req = new GpsCheckInRequest(YUSHAN, YUSHAN_LAT, YUSHAN_LNG, 5.0, clock.instant(), true, null);
        assertThatThrownBy(() -> service.gpsCheckIn(newUser(), req))
                .extracting("reason").isEqualTo(RejectReason.MOCK_LOCATION);
    }

    @Test
    void lowAccuracyIsRejected() {
        assertThatThrownBy(() -> service.gpsCheckIn(newUser(), gps(YUSHAN, YUSHAN_LAT, YUSHAN_LNG, 250)))
                .extracting("reason").isEqualTo(RejectReason.LOW_ACCURACY);
    }

    @Test
    void staleFixIsRejected() {
        Instant old = clock.instant().minus(Duration.ofMinutes(30));
        GpsCheckInRequest req = new GpsCheckInRequest(YUSHAN, YUSHAN_LAT, YUSHAN_LNG, 5.0, old, false, null);
        assertThatThrownBy(() -> service.gpsCheckIn(newUser(), req))
                .extracting("reason").isEqualTo(RejectReason.STALE_TIMESTAMP);
    }

    @Test
    void repeatWithinCooldownIsRejectedAndAllowedAfter() {
        long user = newUser();
        service.gpsCheckIn(user, gps(YUSHAN, YUSHAN_LAT, YUSHAN_LNG, 5));

        assertThatThrownBy(() -> service.gpsCheckIn(user, gps(YUSHAN, YUSHAN_LAT, YUSHAN_LNG, 5)))
                .extracting("reason").isEqualTo(RejectReason.COOLDOWN);

        clock.advance(Duration.ofHours(7)); // 超過 6 小時冷卻 / Past the 6-hour cooldown
        assertThat(service.gpsCheckIn(user, gps(YUSHAN, YUSHAN_LAT, YUSHAN_LNG, 5)).isVerified()).isTrue();
    }

    @Test
    void teleportingIsRejectedButRealisticTravelIsFine() {
        long user = newUser();
        service.gpsCheckIn(user, gps(YUSHAN, YUSHAN_LAT, YUSHAN_LNG, 5));

        // 10 分鐘後出現在約 170 公里外的墾丁 → 瞬移 / Kenting (~170 km) 10 minutes later → teleport
        clock.advance(Duration.ofMinutes(10));
        assertThatThrownBy(() -> service.gpsCheckIn(user, gps(KENTING, KENTING_LAT, KENTING_LNG, 5)))
                .extracting("reason").isEqualTo(RejectReason.IMPOSSIBLE_TRAVEL);

        // 5 小時後抵達是合理的 / Arriving 5 hours later is realistic
        clock.advance(Duration.ofHours(5));
        assertThat(service.gpsCheckIn(user, gps(KENTING, KENTING_LAT, KENTING_LNG, 5)).isVerified()).isTrue();
    }

    @Test
    void manualAndGpsBothLightUpThePin() {
        long user = newUser();
        service.manualCheckIn(user, new ManualCheckInRequest(XIANGSHAN_HIKE, Instant.parse("2024-05-01T00:00:00Z"), null));
        service.gpsCheckIn(user, gps(YUSHAN, YUSHAN_LAT, YUSHAN_LNG, 5));

        assertThat(service.visitedLocationIds(user)).containsExactlyInAnyOrder(YUSHAN, XIANGSHAN_HIKE);
    }
}
