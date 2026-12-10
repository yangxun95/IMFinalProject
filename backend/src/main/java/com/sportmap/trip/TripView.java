package com.sportmap.trip;

import java.time.LocalDateTime;

import com.sportmap.place.Place;
import com.sportmap.place.SportType;

/**
 * 回傳給 App 的行程：行程欄位加上地點名稱、縣市和運動，App 才能直接顯示，不用再查一次地點。
 * A trip as sent to the app: the trip fields plus the place's name, county and sport, so the app
 * can show it without looking the place up again.
 */
public record TripView(
        Long id,
        Long placeId,
        String placeName,
        String county,
        SportType sportType,
        String title,
        LocalDateTime startAt,
        LocalDateTime returnAt,
        double distanceKm,
        int climbM,
        int restMinutes,
        Integer durationMinutes,
        String companions,
        int gearPacked,
        int gearTotal,
        TripStatus status) {

    public static TripView of(Trip t, Place p) {
        return new TripView(t.getId(), t.getPlaceId(), p.getName(), p.getCounty(), p.getSportType(), t.getTitle(),
                t.getStartAt(), t.getReturnAt(), t.getDistanceKm(), t.getClimbM(), t.getRestMinutes(),
                t.getDurationMinutes(), t.getCompanions(), t.getGearPacked(), t.getGearTotal(), t.getStatus());
    }
}
