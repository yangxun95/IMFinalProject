package com.sportmap.trip;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 行程資料表的存取介面 / Data access for trips.
 */
public interface TripRepository extends JpaRepository<Trip, Long> {

    // 某人的所有行程，依出發時間排序 / A user's trips ordered by start time
    List<Trip> findByUserIdOrderByStartAtAsc(Long userId);

    long countByUserId(Long userId);
}
