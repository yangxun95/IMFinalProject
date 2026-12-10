package com.sportmap.place;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 地點資料表的存取介面，Spring 會自動產生實作。
 * Data access for places; Spring generates the implementation.
 */
public interface PlaceRepository extends JpaRepository<Place, Long> {

    // 依運動類型查詢 / Find places by sport type
    List<Place> findBySportType(SportType sportType);

    // 依名稱查詢（給 PlaceSeeder 避免重複）/ Find by exact name (lets PlaceSeeder skip duplicates)
    List<Place> findByName(String name);
}
