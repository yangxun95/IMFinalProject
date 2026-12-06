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
}
