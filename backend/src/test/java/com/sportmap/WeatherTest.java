package com.sportmap;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.web.servlet.MockMvc;

import com.sportmap.trip.weather.CwaForecastParser;
import com.sportmap.trip.weather.HourForecast;

/**
 * 天氣：解析氣象署樣本、沒有授權碼時給示範資料（功能 #23）。
 * Weather: parsing a CWA sample, and demo data without a key (feature #23).
 */
@SpringBootTest
@AutoConfigureMockMvc
class WeatherTest {

    @Autowired
    private MockMvc mockMvc;

    static String sample() throws Exception {
        return new String(new ClassPathResource("cwa/F-D0047-021-sample.json").getInputStream().readAllBytes(),
                StandardCharsets.UTF_8);
    }

    @Test
    void parsesTownshipForecast() throws Exception {
        List<HourForecast> hours = CwaForecastParser.parse(sample(), "仁愛鄉");
        assertEquals(4, hours.size());
        HourForecast first = hours.get(0);
        assertEquals(LocalDateTime.of(2026, 12, 19, 6, 0), first.time());
        assertEquals(-1, first.temperature());
        assertEquals("晴", first.weather());
        assertEquals(10, first.rainChance());
        // 「-」代表沒資料 / "-" means no value
        assertNull(hours.get(1).rainChance());
        assertEquals("多雲短暫雨", hours.get(2).weather());
        // 鄉鎮名稱不對就是空的 / Unknown township gives nothing
        assertTrue(CwaForecastParser.parse(sample(), "不存在鄉").isEmpty());
    }

    @Test
    void withoutAKeyTheForecastIsMarkedDemo() throws Exception {
        mockMvc.perform(get("/api/weather").param("placeId", "1").param("date", "2026-12-19"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.demo", is(true)))
                .andExpect(jsonPath("$.area", is("南投縣仁愛鄉")))
                .andExpect(jsonPath("$.note", notNullValue()))
                .andExpect(jsonPath("$.hours", hasSize(6)))
                .andExpect(jsonPath("$.hours[0].time", is("2026-12-19T05:00:00")));
        mockMvc.perform(get("/api/weather").param("placeId", "9999")).andExpect(status().isNotFound());
    }
}
