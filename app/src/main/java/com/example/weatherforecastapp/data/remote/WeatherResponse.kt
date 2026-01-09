package com.example.weatherforecastapp.data.remote


import com.google.gson.annotations.SerializedName

data class WeatherResponse(
    @SerializedName("list")
    val forecastList: List<ForecastItem>,
    @SerializedName("city")
    val city: City
)

data class ForecastItem(
    @SerializedName("dt")
    val timestamp: Long,
    @SerializedName("main")
    val main: MainData,
    @SerializedName("weather")
    val weather: List<Weather>,
    @SerializedName("wind")
    val wind: Wind,
    @SerializedName("dt_txt")
    val dateTime: String
)

data class MainData(
    @SerializedName("temp")
    val temperature: Double,
    @SerializedName("temp_min")
    val tempMin: Double,
    @SerializedName("temp_max")
    val tempMax: Double,
    @SerializedName("humidity")
    val humidity: Int
)

data class Weather(
    @SerializedName("main")
    val main: String,
    @SerializedName("description")
    val description: String,
    @SerializedName("icon")
    val icon: String
)

data class Wind(
    @SerializedName("speed")
    val speed: Double
)

data class City(
    @SerializedName("name")
    val name: String,
    @SerializedName("country")
    val country: String
)
