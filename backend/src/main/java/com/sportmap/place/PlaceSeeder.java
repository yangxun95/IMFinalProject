package com.sportmap.place;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 第一次啟動時放入示範地點（與 UI 原型相同的 12 個）。資料表已有資料就不動。
 * Seeds the 12 demo places from the UI prototype on first start; does nothing if places already exist.
 */
@Component
public class PlaceSeeder implements CommandLineRunner {

    private final PlaceRepository placeRepository;

    public PlaceSeeder(PlaceRepository placeRepository) {
        this.placeRepository = placeRepository;
    }

    @Override
    public void run(String... args) {
        if (placeRepository.count() > 0) {
            return;
        }
        placeRepository.saveAll(List.of(
                new Place("合歡山主峰", "南投縣", SportType.HIKE, 24.14, 121.27),
                new Place("玉山主峰", "南投縣", SportType.HIKE, 23.47, 120.96),
                new Place("雪山主峰", "台中市", SportType.HIKE, 24.38, 121.23),
                new Place("七星山", "台北市", SportType.HIKE, 25.17, 121.55),
                new Place("小琉球浮潛", "屏東縣", SportType.WATER, 22.34, 120.37),
                new Place("墾丁南灣", "屏東縣", SportType.WATER, 22.00, 120.76),
                new Place("龜山島海泳", "宜蘭縣", SportType.WATER, 24.84, 121.90),
                new Place("大佳河濱路跑", "台北市", SportType.RUN, 25.06, 121.42),
                new Place("台南古都馬拉松", "台南市", SportType.RUN, 23.00, 120.20),
                new Place("日月潭環湖", "南投縣", SportType.BIKE, 23.86, 120.91),
                new Place("太魯閣峽谷", "花蓮縣", SportType.BIKE, 24.17, 121.55),
                new Place("花東縱谷", "台東縣", SportType.BIKE, 23.15, 121.22)));
    }
}
