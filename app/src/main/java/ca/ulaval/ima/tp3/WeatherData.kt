package ca.ulaval.ima.tp3

import java.io.Serializable

data class WeatherData(
    val cityName: String,
    val currentTemperature: Double,
    val minTemperature: Double,
    val maxTemperature: Double,
    val humidity: Int,
    val windSpeed: Double,
    val pressure: Double,
    val feelsLike: Double,
    val description: String,
    val observationTime: String,
    val iconType: WeatherIconType
) : Serializable

enum class WeatherIconType : Serializable {
    SUNNY,
    CLOUDY,
    RAINY,
    SNOWY
}
