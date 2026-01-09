package com.example.weatherforecastapp.data.repository
import com.example.weatherforecastapp.data.local.WeatherDao
import com.example.weatherforecastapp.data.local.WeatherEntity
import com.example.weatherforecastapp.data.remote.WeatherApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.text.SimpleDateFormat
import java.util.*

class WeatherRepository(
    private val weatherDao: WeatherDao,
    private val apiService: WeatherApiService
) {

    companion object {
        // Get your free API key from: https://openweathermap.org/api
        private const val API_KEY = "314447f14c73b818ba010a8d7cd4e2a7" // Replace with your API key
    }

    // Get weather from local database
    fun getLocalWeather(cityName: String): Flow<List<WeatherEntity>> {
        return weatherDao.getWeatherForCity(cityName)
    }

    fun getLatestForecast(): Flow<List<WeatherEntity>> {
        return weatherDao.getLatestForecast()
    }

    // Fetch weather from API and save to database
    suspend fun fetchAndSaveWeather(cityName: String): Result<List<WeatherEntity>> {
        return try {
            val response = apiService.getWeatherForecast(cityName, API_KEY)

            if (response.isSuccessful && response.body() != null) {
                val weatherResponse = response.body()!!

                // Group forecasts by date and get one per day
                val dailyForecasts = weatherResponse.forecastList
                    .groupBy { it.dateTime.split(" ")[0] }
                    .map { it.value.first() }
                    .take(3)

                val weatherEntities = dailyForecasts.map { forecast ->
                    WeatherEntity(
                        cityName = weatherResponse.city.name,
                        date = forecast.dateTime.split(" ")[0],
                        temperature = forecast.main.temperature,
                        tempMin = forecast.main.tempMin,
                        tempMax = forecast.main.tempMax,
                        weatherCondition = forecast.weather.first().main,
                        weatherDescription = forecast.weather.first().description,
                        weatherIcon = forecast.weather.first().icon,
                        humidity = forecast.main.humidity,
                        windSpeed = forecast.wind.speed
                    )
                }

                // Clear old data for this city and insert new
                weatherDao.deleteWeatherForCity(cityName)
                weatherDao.insertWeatherForecast(weatherEntities)

                Result.success(weatherEntities)
            } else {
                Result.failure(Exception("Failed to fetch weather: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
