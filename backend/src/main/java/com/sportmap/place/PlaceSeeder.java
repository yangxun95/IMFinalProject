package com.sportmap.place;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 啟動時放入示範地點（與 UI 原型相同的 12 個）。
 * 已經有同名地點就不重複新增，只補上還沒有的詳細資料（海拔、距離、難度），
 * 所以舊的資料庫不用刪掉重建。
 *
 * Seeds the 12 demo places from the UI prototype on start.
 * A place whose name already exists is not added again; only its missing details are filled in,
 * so existing databases do not need to be recreated.
 */
@Component
public class PlaceSeeder implements CommandLineRunner {

    private final PlaceRepository placeRepository;

    public PlaceSeeder(PlaceRepository placeRepository) {
        this.placeRepository = placeRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // 名稱、縣市、鄉鎮、運動、緯度、經度、海拔、距離、難度
        // Name, county, township, sport, lat, lon, elevation, distance, difficulty
        seed("合歡山主峰", "南投縣", "仁愛鄉", SportType.HIKE, 24.14, 121.27, 3417, 2.2, "入門");
        seed("玉山主峰", "南投縣", "信義鄉", SportType.HIKE, 23.47, 120.96, 3952, 10.9, "進階");
        seed("雪山主峰", "台中市", "和平區", SportType.HIKE, 24.38, 121.23, 3886, 10.9, "進階");
        seed("七星山", "台北市", "北投區", SportType.HIKE, 25.17, 121.55, 1120, 2.4, "入門");
        seed("小琉球浮潛", "屏東縣", "琉球鄉", SportType.WATER, 22.34, 120.37, null, null, "入門");
        seed("墾丁南灣", "屏東縣", "恆春鎮", SportType.WATER, 22.00, 120.76, null, null, "入門");
        seed("龜山島海泳", "宜蘭縣", "頭城鎮", SportType.WATER, 24.84, 121.90, null, 1.5, "進階");
        seed("大佳河濱路跑", "台北市", "中山區", SportType.RUN, 25.06, 121.42, null, 5.0, "入門");
        seed("台南古都馬拉松", "台南市", "東區", SportType.RUN, 23.00, 120.20, null, 42.2, "進階");
        seed("日月潭環湖", "南投縣", "魚池鄉", SportType.BIKE, 23.86, 120.91, null, 30.0, "中級");
        seed("太魯閣峽谷", "花蓮縣", "秀林鄉", SportType.BIKE, 24.17, 121.55, null, 19.0, "中級");
        seed("花東縱谷", "台東縣", "池上鄉", SportType.BIKE, 23.15, 121.22, null, 40.0, "中級");
    }

    private void seed(String name, String county, String township, SportType sport, double lat, double lon,
                      Integer elevationM, Double distanceKm, String difficulty) {
        List<Place> existing = placeRepository.findByName(name);
        if (existing.isEmpty()) {
            placeRepository.save(new Place(name, county, sport, lat, lon)
                    .withDetails(township, elevationM, distanceKm, difficulty));
            return;
        }
        // 舊資料庫的地點沒有詳細資料，補上 / Fill in details for places created before these columns existed
        for (Place p : existing) {
            if (p.getDifficulty() == null) {
                placeRepository.save(p.withDetails(township, elevationM, distanceKm, difficulty));
            }
        }
    }
}
