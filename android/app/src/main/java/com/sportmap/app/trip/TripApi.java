package com.sportmap.app.trip;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

/**
 * 行程 API，對應後端 TripController。用法：ApiClient.create(TripApi.class)。
 * Trip API, matching the backend TripController. Use ApiClient.create(TripApi.class).
 */
public interface TripApi {

    @GET("api/trips")
    Call<List<Trip>> listTrips();

    @GET("api/trips/{id}")
    Call<Trip> getTrip(@Path("id") long id);

    @POST("api/trips")
    Call<Trip> createTrip(@Body TripRequest request);

    @DELETE("api/trips/{id}")
    Call<Void> deleteTrip(@Path("id") long id);
}
