package com.imfinal.checkin.web;

import com.imfinal.checkin.domain.Location;
import com.imfinal.checkin.repository.LocationRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 地點清單（暫時版，正式版由 #6 地點資料庫負責）。手動打卡時讓使用者選地點用。
 * Location list (temporary; module #6 owns the real one). Used for picking a place in manual check-in.
 */
@RestController
@RequestMapping("/api/locations")
public class LocationController {

    private final LocationRepository repository;

    public LocationController(LocationRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Location> list() {
        return repository.findAll();
    }
}
