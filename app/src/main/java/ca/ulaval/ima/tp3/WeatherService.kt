package ca.ulaval.ima.tp3

import java.io.BufferedReader
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONArray
import org.json.JSONObject

object WeatherService {

    private const val WEATHER_URL =
        "https://api.open-meteo.com/v1/forecast?latitude=46.8139&longitude=-71.2080&current=temperature_2m,relative_humidity_2m,apparent_temperature,is_day,weather_code,pressure_msl,wind_speed_10m&daily=temperature_2m_max,temperature_2m_min&timezone=America%2FToronto&forecast_days=1"

    fun fetchWeatherForQuebec(): Result<WeatherData> {
        return runCatching {
            val connection = (URL(WEATHER_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/json")
            }

            try {
                val responseCode = connection.responseCode
                if (responseCode !in 200..299) {
                    throw IOException("Réponse API invalide : $responseCode")
                }

                val payload = connection.inputStream.bufferedReader().use(BufferedReader::readText)
                parseWeather(payload)
            } finally {
                connection.disconnect()
            }
        }
    }

    private fun parseWeather(payload: String): WeatherData {
        val root = JSONObject(payload)
        val current = root.optJSONObject("current")
            ?: throw IllegalStateException("Données météo indisponibles.")
        val daily = root.optJSONObject("daily")
            ?: throw IllegalStateException("Prévisions quotidiennes indisponibles.")

        val currentTemperature = current.optDouble("temperature_2m", Double.NaN)
        val humidity = current.optInt("relative_humidity_2m", -1)
        val feelsLike = current.optDouble("apparent_temperature", Double.NaN)
        val weatherCode = current.optInt("weather_code", Int.MIN_VALUE)
        val pressure = current.optDouble("pressure_msl", Double.NaN)
        val windSpeed = current.optDouble("wind_speed_10m", Double.NaN)
        val isDay = current.optInt("is_day", 1) == 1
        val observationTime = current.optString("time", "")

        if (
            currentTemperature.isNaN() ||
            humidity < 0 ||
            feelsLike.isNaN() ||
            weatherCode == Int.MIN_VALUE ||
            pressure.isNaN() ||
            windSpeed.isNaN() ||
            observationTime.isBlank()
        ) {
            throw IllegalStateException("Les données météo reçues sont incomplètes.")
        }

        val minTemperature = daily.optJSONArray("temperature_2m_min").firstDoubleOrNull()
            ?: currentTemperature
        val maxTemperature = daily.optJSONArray("temperature_2m_max").firstDoubleOrNull()
            ?: currentTemperature

        val weatherMeta = mapWeatherCode(weatherCode, isDay)

        return WeatherData(
            cityName = "Québec",
            currentTemperature = currentTemperature,
            minTemperature = minTemperature,
            maxTemperature = maxTemperature,
            humidity = humidity,
            windSpeed = windSpeed,
            pressure = pressure,
            feelsLike = feelsLike,
            description = weatherMeta.description,
            observationTime = observationTime,
            iconType = weatherMeta.iconType
        )
    }

    private fun JSONArray?.firstDoubleOrNull(): Double? {
        if (this == null || length() == 0) {
            return null
        }

        val value = optDouble(0, Double.NaN)
        return value.takeUnless { it.isNaN() }
    }

    private fun mapWeatherCode(code: Int, isDay: Boolean): WeatherMeta {
        return when (code) {
            0 -> WeatherMeta(if (isDay) "Ensoleillé" else "Ciel dégagé", WeatherIconType.SUNNY)
            1 -> WeatherMeta("Peu nuageux", WeatherIconType.SUNNY)
            2 -> WeatherMeta("Partiellement nuageux", WeatherIconType.CLOUDY)
            3 -> WeatherMeta("Couvert", WeatherIconType.CLOUDY)
            45, 48 -> WeatherMeta("Brouillard", WeatherIconType.CLOUDY)
            51, 53, 55, 56, 57 -> WeatherMeta("Bruine", WeatherIconType.RAINY)
            61, 63, 65, 66, 67, 80, 81, 82 -> WeatherMeta("Pluie", WeatherIconType.RAINY)
            71, 73, 75, 77, 85, 86 -> WeatherMeta("Neige", WeatherIconType.SNOWY)
            95, 96, 99 -> WeatherMeta("Orage", WeatherIconType.RAINY)
            else -> WeatherMeta("Conditions variables", WeatherIconType.CLOUDY)
        }
    }

    private data class WeatherMeta(
        val description: String,
        val iconType: WeatherIconType
    )
}
