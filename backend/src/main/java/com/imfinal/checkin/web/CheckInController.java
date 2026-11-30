package com.imfinal.checkin.web;

import com.imfinal.checkin.service.CheckInService;
import com.imfinal.checkin.web.dto.CheckInResponse;
import com.imfinal.checkin.web.dto.GpsCheckInRequest;
import com.imfinal.checkin.web.dto.ManualCheckInRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 打卡 REST API。
 * Check-in REST API.
 *
 * 使用者身分暫時用 X-User-Id 標頭傳入，等 #1 會員模組完成後改為從 JWT 取得。
 * The user is passed in the X-User-Id header for now; switch to the JWT once member module #1 is done.
 */
@RestController
@RequestMapping("/api/checkins")
public class CheckInController {

    private final CheckInService service;

    public CheckInController(CheckInService service) {
        this.service = service;
    }

    /** #9 手動打卡 / Manual check-in */
    @PostMapping("/manual")
    @ResponseStatus(HttpStatus.CREATED)
    public CheckInResponse manual(@RequestHeader("X-User-Id") Long userId,
                                  @Valid @RequestBody ManualCheckInRequest req) {
        return CheckInResponse.from(service.manualCheckIn(userId, req));
    }

    /** #8 GPS 打卡 / GPS check-in */
    @PostMapping("/gps")
    @ResponseStatus(HttpStatus.CREATED)
    public CheckInResponse gps(@RequestHeader("X-User-Id") Long userId,
                               @Valid @RequestBody GpsCheckInRequest req) {
        return CheckInResponse.from(service.gpsCheckIn(userId, req));
    }

    /** 打卡紀錄 / Check-in history */
    @GetMapping
    public List<CheckInResponse> history(@RequestHeader("X-User-Id") Long userId) {
        return service.history(userId).stream().map(CheckInResponse::from).toList();
    }

    /** 已點亮的地點 ID（給地圖模組用） / Visited location IDs (for the map module) */
    @GetMapping("/visited-locations")
    public List<Long> visited(@RequestHeader("X-User-Id") Long userId) {
        return service.visitedLocationIds(userId);
    }
}
