package com.imfinal.checkin.repository;

import com.imfinal.checkin.domain.CheckIn;
import com.imfinal.checkin.domain.CheckInType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * 打卡紀錄資料存取。
 * Data access for check-in records.
 */
public interface CheckInRepository extends JpaRepository<CheckIn, Long> {

    /** 使用者所有打卡，新到舊 / All check-ins of a user, newest first */
    List<CheckIn> findByUserIdOrderByActivityTimeDesc(Long userId);

    /** 使用者最近一筆 GPS 打卡（防作弊：瞬移偵測用） / Latest GPS check-in (for impossible-travel detection) */
    Optional<CheckIn> findFirstByUserIdAndTypeOrderByActivityTimeDesc(Long userId, CheckInType type);

    /** 冷卻時間內是否已在同地點 GPS 打卡過 / Whether a GPS check-in at this location exists since a time */
    boolean existsByUserIdAndLocationIdAndTypeAndActivityTimeAfter(
            Long userId, Long locationId, CheckInType type, Instant since);

    /** 同一天是否已手動打卡過同一地點（避免重複補登） / Duplicate manual entry for same location within a time range */
    boolean existsByUserIdAndLocationIdAndTypeAndActivityTimeBetween(
            Long userId, Long locationId, CheckInType type, Instant from, Instant to);

    /**
     * 使用者去過的地點 ID（地圖點亮用：有任何打卡就變彩色）。
     * Distinct location IDs a user has visited (for lighting up pins on the map).
     */
    @Query("select distinct c.location.id from CheckIn c where c.userId = :userId")
    List<Long> findVisitedLocationIds(@Param("userId") Long userId);
}
