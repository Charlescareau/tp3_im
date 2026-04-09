package ca.ulaval.ima.tp3

import java.util.Locale

object WeatherUiMapper {

    fun iconRes(iconType: WeatherIconType): Int {
        return when (iconType) {
            WeatherIconType.SUNNY -> R.drawable.ic_weather_sunny
            WeatherIconType.CLOUDY -> R.drawable.ic_weather_cloudy
            WeatherIconType.RAINY -> R.drawable.ic_weather_rainy
            WeatherIconType.SNOWY -> R.drawable.ic_weather_snowy
        }
    }

    fun formatTemperature(value: Double): String {
        return String.format(Locale.getDefault(), "%.1f °C", value)
    }

    fun formatHumidity(value: Int): String {
        return String.format(Locale.getDefault(), "%d %%", value)
    }

    fun formatWind(value: Double): String {
        return String.format(Locale.getDefault(), "%.1f km/h", value)
    }

    fun formatPressure(value: Double): String {
        return String.format(Locale.getDefault(), "%.0f hPa", value)
    }

    fun formatObservationTime(value: String): String {
        return value.replace("T", " à ")
    }
}
