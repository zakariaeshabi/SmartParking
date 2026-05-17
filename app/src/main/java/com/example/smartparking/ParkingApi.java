package com.example.smartparking;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface ParkingApi {

    @GET("api/parkings")
    Call<List<Parking>> getParkings();

    @GET("api/parkings/{id}")
    Call<Parking> getParkingById(@Path("id") String id);

    @POST("api/reservations")
    Call<ReservationResponse> reserver(@Body ReservationRequest request);
}