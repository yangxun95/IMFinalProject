package com.sportmap.place;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * 地點 API（工作包 C 的範例，其他工作包可以照這個寫法做）。
 * Place API. Work package C's example; other packages can follow the same pattern.
 *
 * GET /api/places            全部地點 / all places
 * GET /api/places?sport=HIKE 只看登山 / hiking only
 * GET /api/places/{id}       單一地點詳情，找不到回 404 / one place, 404 if not found
 */
@RestController
@RequestMapping("/api/places")
public class PlaceController {

    private final PlaceRepository placeRepository;

    public PlaceController(PlaceRepository placeRepository) {
        this.placeRepository = placeRepository;
    }

    @GetMapping
    public List<Place> list(@RequestParam(required = false) SportType sport) {
        if (sport == null) {
            return placeRepository.findAll();
        }
        return placeRepository.findBySportType(sport);
    }

    @GetMapping("/{id}")
    public Place get(@PathVariable Long id) {
        return placeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到這個地點 / Place not found"));
    }
}
