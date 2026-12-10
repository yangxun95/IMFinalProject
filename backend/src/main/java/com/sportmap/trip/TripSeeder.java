package com.sportmap.trip;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.sportmap.common.CurrentUser;
import com.sportmap.place.Place;
import com.sportmap.place.PlaceRepository;

/**
 * 示範使用者沒有任何行程時，放入與 UI 原型相同的行程（1 個即將出發、2 個已完成）。
 * 在 PlaceSeeder 之後執行，因為行程要指向地點。
 *
 * Gives the demo user the prototype's trips (one upcoming, two done) when they have none.
 * Runs after PlaceSeeder because trips point at places.
 */
@Component
@Order(2)
public class TripSeeder implements CommandLineRunner {

    private final TripRepository tripRepository;
    private final PlaceRepository placeRepository;

    public TripSeeder(TripRepository tripRepository, PlaceRepository placeRepository) {
        this.tripRepository = tripRepository;
        this.placeRepository = placeRepository;
    }

    @Override
    public void run(String... args) {
        long user = CurrentUser.DEMO_USER_ID;
        if (tripRepository.countByUserId(user) > 0) {
            return;
        }
        // 松雪樓→合歡山主峰 原路來回 4.4 km、爬升 312 m / Round trip 4.4 km with 312 m climb
        tripRepository.save(new Trip(user, placeId("合歡山主峰"), "合歡山主峰 雪季二訪",
                LocalDateTime.of(2026, 12, 19, 5, 0), 4.4, 312, 30, "小美、大熊", 5, 8));

        Trip qixing = new Trip(user, placeId("七星山"), "七星山 主東峰",
                LocalDateTime.of(2026, 10, 4, 8, 0), 4.0, 300, 0, null, 6, 6);   // 2 時 30 分 / 2 h 30 min
        qixing.setStatus(TripStatus.DONE);
        Trip taroko = new Trip(user, placeId("太魯閣峽谷"), "太魯閣峽谷 騎車",
                LocalDateTime.of(2026, 11, 15, 9, 0), 3.0, 0, 10, null, 5, 5);   // 1 時 40 分 / 1 h 40 min
        taroko.setStatus(TripStatus.DONE);
        tripRepository.saveAll(List.of(qixing, taroko));
    }

    private Long placeId(String name) {
        List<Place> found = placeRepository.findByName(name);
        if (found.isEmpty()) {
            throw new IllegalStateException("PlaceSeeder 應該先建立地點 / PlaceSeeder should have created " + name);
        }
        return found.get(0).getId();
    }
}
