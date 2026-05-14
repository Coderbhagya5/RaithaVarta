package com.example.raithavarta

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherAPI {
    @GET("weather")
    fun getWeather(
        @Query("q") city: String,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric"
    ): Call<WeatherResponse>
}

data class WeatherResponse(
    val main: Main,
    val weather: List<WeatherInfo>,
    val name: String
)

data class Main(val temp: Double)
data class WeatherInfo(val main: String, val description: String)