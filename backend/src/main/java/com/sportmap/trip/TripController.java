package com.sportmap.trip;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.sportmap.common.CurrentUser;
import com.sportmap.place.Place;
import com.sportmap.place.PlaceRepository;
import com.sportmap.place.SportType;

/**
 * 行程 API（工作包 I）。只能看到、刪除自己的行程。
 * Trip API (work package I). Users only see and delete their own trips.
 *
 * GET    /api/trips       我的行程（依出發時間）/ my trips by start time
 * GET    /api/trips/{id}  一個行程 / one trip
 * POST   /api/trips       新增行程，後端依運動算預計結束時間 / create a trip; the backend computes the return time for its sport
 * DELETE /api/trips/{id}  刪除行程 / delete a trip
 */
@RestController
@RequestMapping("/api/trips")
public class TripController {

    private final TripRepository tripRepository;
    private final PlaceRepository placeRepository;

    public TripController(TripRepository tripRepository, PlaceRepository placeRepository) {
        this.tripRepository = tripRepository;
        this.placeRepository = placeRepository;
    }

    @GetMapping
    public List<TripView> list() {
        return tripRepository.findByUserIdOrderByStartAtAsc(CurrentUser.id()).stream().map(this::view).toList();
    }

    @GetMapping("/{id}")
    public TripView get(@PathVariable Long id) {
        return view(findMine(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TripView create(@Valid @RequestBody TripRequest request) {
        Place place = placeRepository.findById(request.placeId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "找不到這個地點 / Unknown place"));
        SportType sport = place.getSportType();
        if (sport == SportType.WATER && request.durationMinutes() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "水上活動要填活動時間 / Water sports need durationMinutes");
        }
        if (sport != SportType.WATER && request.distanceKm() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "要填距離 / distanceKm is required");
        }
        if (request.gearPacked() > request.gearTotal()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "已準備的裝備比總數多 / More gear packed than listed");
        }
        Trip trip = new Trip(CurrentUser.id(), place.getId(), sport, request.title().trim(), request.startAt(),
                request.distanceKm(), request.climbM(), request.restMinutes(),
                sport == SportType.WATER ? request.durationMinutes() : null,
                request.companions(), request.gearPacked(), request.gearTotal());
        return view(tripRepository.save(trip));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        tripRepository.delete(findMine(id));
    }

    // 加上地點資料 / Attach the place's data
    private TripView view(Trip trip) {
        Place place = placeRepository.findById(trip.getPlaceId())
                .orElseThrow(() -> new IllegalStateException("行程指向不存在的地點 / Trip points at a missing place"));
        return TripView.of(trip, place);
    }

    // 找自己的行程；別人的行程也當作找不到 / Find one of my trips; someone else's counts as not found
    private Trip findMine(Long id) {
        return tripRepository.findById(id)
                .filter(t -> t.getUserId().equals(CurrentUser.id()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "找不到這個行程 / Trip not found"));
    }
}
