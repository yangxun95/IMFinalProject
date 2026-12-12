package com.sportmap;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import com.sun.net.httpserver.HttpServer;

/**
 * 有授權碼時：在測試裡開一個假的氣象署伺服器回傳樣本，確認整條路（網址、參數、解析、篩選日期）都對。
 * With a key: a fake CWA server inside the test returns the sample, checking the URL, parameters, parsing and
 * date filter end to end.
 */
@SpringBootTest
@AutoConfigureMockMvc
class WeatherFromCwaTest {

    private static final List<String> REQUESTS = new ArrayList<>();
    private static HttpServer server;

    @DynamicPropertySource
    static void fakeCwa(DynamicPropertyRegistry registry) throws Exception {
        String body = WeatherTest.sample();
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            REQUESTS.add(URLDecoder.decode(exchange.getRequestURI().getRawPath() + "?" + exchange.getRequestURI().getRawQuery(),
                    StandardCharsets.UTF_8));
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
        server.start();
        registry.add("sportmap.cwa.api-key", () -> "TEST-KEY");
        registry.add("sportmap.cwa.base-url", () -> "http://127.0.0.1:" + server.getAddress().getPort() + "/");
    }

    @AfterAll
    static void stop() {
        server.stop(0);
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    void forecastComesFromCwaForTheRightTownship() throws Exception {
        mockMvc.perform(get("/api/weather").param("placeId", "1").param("date", "2026-12-19"))
                .andExpect(jsonPath("$.demo", is(false)))
                .andExpect(jsonPath("$.note", nullValue()))
                .andExpect(jsonPath("$.hours", hasSize(3)))   // 12/20 那筆被篩掉 / The 12/20 entry is filtered out
                .andExpect(jsonPath("$.hours[2].weather", is("多雲短暫雨")))
                .andExpect(jsonPath("$.hours[2].rainChance", is(60)));
        String request = REQUESTS.get(0);
        // 南投縣的資料集，只問仁愛鄉 / Nantou's dataset, asking only for 仁愛鄉
        assertTrue(request.startsWith("/F-D0047-021?"), request);
        assertTrue(request.contains("LocationName=仁愛鄉"), request);
        assertTrue(request.contains("Authorization=TEST-KEY"), request);

        // 超過 3 天沒有預報，不是示範資料而是說明 / Beyond 3 days: a note, not demo data
        mockMvc.perform(get("/api/weather").param("placeId", "1").param("date", "2027-01-30"))
                .andExpect(jsonPath("$.demo", is(false)))
                .andExpect(jsonPath("$.hours", hasSize(0)))
                .andExpect(jsonPath("$.note", is("鄉鎮預報只有未來 3 天，出發前 3 天內再來看")));
        // 30 分鐘內同一個鄉鎮只問一次 / The same township is fetched once per 30 minutes
        assertTrue(REQUESTS.size() == 1, REQUESTS.toString());
    }
}
