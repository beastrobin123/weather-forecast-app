package com.example.weatherforecastapp.data.remote

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {

    // Using OpenWeatherMap 5 day / 3 hour forecast API (Free tier)
    @GET("data/2.5/forecast")
    suspend fun getWeatherForecast(
        @Query("q") cityName: String,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric",
        @Query("cnt") count: Int = 24  // Get 3 days (8 timestamps per day)
    ): Response<WeatherResponse>
}