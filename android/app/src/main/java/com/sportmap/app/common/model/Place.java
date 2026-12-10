package com.sportmap.app.common.model;

/**
 * 地點，欄位名稱必須和後端 JSON 一樣。
 * A place; field names must match the backend JSON exactly.
 */
public class Place {

    public long id;
    public String name;        // 地點名稱 / Place name
    public String county;      // 縣市 / County or city
    public String sportType;   // HIKE、WATER、RUN、BIKE
    public double latitude;    // 緯度 / Latitude
    public double longitude;   // 經度 / Longitude
    public String township;    // 鄉鎮市區 / Township or district
    public Integer elevationM; // 海拔（公尺），只有登山有 / Elevation in meters, hiking only (may be null)
    public Double distanceKm;  // 路線長度（公里）/ Route length in km (may be null)
    public String difficulty;  // 入門、中級、進階 / Difficulty
}
