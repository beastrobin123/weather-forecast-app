package com.example.weatherforecastapp.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeatherForecast(forecasts: List<WeatherEntity>)

    @Query("SELECT * FROM weather_forecast WHERE cityName = :cityName ORDER BY date ASC")
    fun getWeatherForCity(cityName: String): Flow<List<WeatherEntity>>

    @Query("SELECT * FROM weather_forecast ORDER BY timestamp DESC LIMIT 3")
    fun getLatestForecast(): Flow<List<WeatherEntity>>

    @Query("DELETE FROM weather_forecast WHERE cityName = :cityName")
    suspend fun deleteWeatherForCity(cityName: String)

    @Query("DELETE FROM weather_forecast")
    suspend fun clearAllForecasts()
}