package com.sportmap.trip.weather;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.sportmap.place.Place;

/**
 * 天氣預報（功能 #23），資料來自中央氣象署開放資料「鄉鎮天氣預報－未來 3 天」：溫度逐時、降雨機率每 3 小時一段。
 * 注意：鄉鎮預報代表鄉鎮的聚落，不是山頂；高山地點要另外用登山（育樂）預報。
 *
 * 授權碼從環境變數 CWA_API_KEY 讀（application.yml 的 sportmap.cwa.api-key），不能寫進程式或 GitHub。
 * 沒有授權碼、氣象署連不到、或地點沒有鄉鎮資料時，回傳 demo = true 的示範資料，App 會標「示範資料」，
 * 所以沒申請授權碼的組員也能正常開發。同一個鄉鎮 30 分鐘內只問氣象署一次。
 *
 * Weather forecast (feature #23) from the Central Weather Administration's 3-day township forecast (hourly
 * temperature, 3-hour rain chance). It describes the township's settlement, not a summit; high mountains need the
 * mountain (recreation) forecast.
 * The key comes from the CWA_API_KEY environment variable and must never be committed. Without a key, when CWA
 * is unreachable, or when a place has no township, the answer is demo data with demo = true, which the app labels,
 * so teammates without a key can still work. Each township is fetched at most once per 30 minutes.
 */
@Service
public class WeatherService {

    static final String SOURCE = "中央氣象署 鄉鎮天氣預報（溫度逐時，降雨機率 3 小時一段）";
    private static final Duration CACHE_FOR = Duration.ofMinutes(30);
    private static final Logger log = LoggerFactory.getLogger(WeatherService.class);

    private final String apiKey;
    private final String baseUrl;
    private final RestClient http = RestClient.create();
    // 鄉鎮 → 上次拿到的資料 / Township → last answer from CWA
    private final Map<String, Cached> cache = new ConcurrentHashMap<>();

    private record Cached(LocalDateTime at, List<HourForecast> hours) {
    }

    public WeatherService(@Value("${sportmap.cwa.api-key:}") String apiKey,
                          @Value("${sportmap.cwa.base-url:https://opendata.cwa.gov.tw/api/v1/rest/datastore/}") String baseUrl) {
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.baseUrl = baseUrl;
    }

    public boolean hasKey() {
        return !apiKey.isEmpty();
    }

    /**
     * 這個地點某一天的預報；date 是 null 就給接下來 24 小時。
     * The forecast for a place on one day, or the next 24 hours when date is null.
     */
    public WeatherForecast forecast(Place place, LocalDate date, LocalDateTime now) {
        String area = place.getCounty() + (place.getTownship() != null ? place.getTownship() : "");
        String dataset = CwaDatasets.threeDay(place.getCounty());
        if (place.getTownship() == null || dataset == null) {
            return demo(place, area, date, now, "這個地點沒有鄉鎮資料，先顯示示範資料");
        }
        if (!hasKey()) {
            return demo(place, area, date, now, "還沒設定氣象署授權碼（CWA_API_KEY），先顯示示範資料");
        }
        List<HourForecast> all;
        try {
            all = hours(dataset, place.getTownship(), now);
        } catch (Exception e) {
            // 不要把網址印出來，網址裡有授權碼 / Do not log the URL: it contains the key
            log.warn("氣象署預報讀取失敗 / CWA forecast failed: {}", e.getClass().getSimpleName());
            return demo(place, area, date, now, "氣象署暫時連不到，先顯示示範資料");
        }
        List<HourForecast> picked = pick(all, date, now);
        String note = picked.isEmpty() ? "鄉鎮預報只有未來 3 天，出發前 3 天內再來看" : null;
        return new WeatherForecast(place.getName(), area, SOURCE, now, false, note, picked);
    }

    private List<HourForecast> hours(String dataset, String township, LocalDateTime now) throws Exception {
        String cacheKey = dataset + "/" + township;
        Cached c = cache.get(cacheKey);
        if (c != null && c.at().plus(CACHE_FOR).isAfter(now)) {
            return c.hours();
        }
        String url = baseUrl + dataset
                + "?Authorization=" + enc(apiKey)
                + "&format=JSON"
                + "&LocationName=" + enc(township)
                + "&ElementName=" + enc(CwaForecastParser.TEMPERATURE + "," + CwaForecastParser.WEATHER + "," + CwaForecastParser.RAIN);
        String json = http.get().uri(java.net.URI.create(url)).retrieve().body(String.class);
        List<HourForecast> parsed = CwaForecastParser.parse(json, township);
        cache.put(cacheKey, new Cached(now, parsed));
        return parsed;
    }

    // 指定日期就取那天；沒指定就取現在起 24 小時 / That day, or the next 24 hours
    static List<HourForecast> pick(List<HourForecast> all, LocalDate date, LocalDateTime now) {
        List<HourForecast> out = new ArrayList<>();
        for (HourForecast h : all) {
            boolean keep = date != null
                    ? h.time().toLocalDate().equals(date)
                    : !h.time().isBefore(now.minusHours(3)) && h.time().isBefore(now.plusHours(24));
            if (keep) {
                out.add(h);
            }
        }
        return out;
    }

    /**
     * 示範資料：與 UI 原型相同的合歡山清晨（05～10 時）。
     * Demo data: the prototype's early morning on Hehuan (05:00-10:00).
     */
    static WeatherForecast demo(Place place, String area, LocalDate date, LocalDateTime now, String note) {
        LocalDate day = date != null ? date : now.toLocalDate();
        int[][] h = {{5, -2}, {6, -1}, {7, 0}, {8, 3}, {9, 5}, {10, 7}};
        String[] w = {"晴", "晴", "晴", "晴", "多雲", "多雲"};
        List<HourForecast> hours = new ArrayList<>();
        for (int i = 0; i < h.length; i++) {
            hours.add(new HourForecast(day.atTime(h[i][0], 0), h[i][1], w[i], 10));
        }
        return new WeatherForecast(place.getName(), area, "示範資料", now, true, note, hours);
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
