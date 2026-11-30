package com.imfinal.checkin.repository;

import com.imfinal.checkin.domain.Location;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 地點資料存取。
 * Data access for locations.
 */
public interface LocationRepository extends JpaRepository<Location, Long> {
}
