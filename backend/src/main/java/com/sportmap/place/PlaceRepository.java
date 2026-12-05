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
}
