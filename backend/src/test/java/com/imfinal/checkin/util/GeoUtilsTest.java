package com.imfinal.checkin.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

/**
 * 距離公式測試。
 * Tests for the distance formula.
 */
class GeoUtilsTest {

    @Test
    void samePointIsZero() {
        assertThat(GeoUtils.distanceMeters(25.0, 121.5, 25.0, 121.5)).isZero();
    }

    @Test
    void taipei101ToTaipeiMainStationIsAbout5Km() {
        // 台北 101 → 台北車站，直線約 5.1 公里 / Taipei 101 to Taipei Main Station, ~5.1 km straight line
        double d = GeoUtils.distanceMeters(25.0340, 121.5645, 25.0478, 121.5170);
        assertThat(d).isCloseTo(5_000, within(300.0));
    }

    @Test
    void oneThousandthDegreeLatitudeIsAbout111m() {
        // 緯度 0.001 度 ≈ 111 公尺 / 0.001° latitude ≈ 111 m
        assertThat(GeoUtils.distanceMeters(23.0, 121.0, 23.001, 121.0)).isCloseTo(111.2, within(0.5));
    }
}
