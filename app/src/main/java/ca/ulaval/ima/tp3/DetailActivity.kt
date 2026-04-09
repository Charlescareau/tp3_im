package ca.ulaval.ima.tp3

import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.ComponentActivity

class DetailActivity : ComponentActivity() {

    private var weatherData: WeatherData? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        weatherData = savedInstanceState?.getWeatherData(WeatherActivity.KEY_WEATHER_DATA)
            ?: intent.getWeatherData(WeatherActivity.KEY_WEATHER_DATA)

        findViewById<Button>(R.id.btnBack).setOnClickListener {
            finish()
        }

        if (weatherData == null) {
            findViewById<View>(R.id.detailContentContainer).visibility = View.GONE
            findViewById<TextView>(R.id.txtDetailUnavailable).visibility = View.VISIBLE
            return
        }

        populateContent(weatherData!!)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        weatherData?.let {
            outState.putSerializable(WeatherActivity.KEY_WEATHER_DATA, it)
        }
    }

    private fun populateContent(weatherData: WeatherData) {
        findViewById<TextView>(R.id.txtDetailCity).text = weatherData.cityName
        findViewById<TextView>(R.id.txtDetailCurrentTemp).text =
            WeatherUiMapper.formatTemperature(weatherData.currentTemperature)
        findViewById<TextView>(R.id.txtDetailDescription).text = weatherData.description
        findViewById<TextView>(R.id.txtDetailObservation).text = getString(
            R.string.observation_prefix,
            WeatherUiMapper.formatObservationTime(weatherData.observationTime)
        )
        findViewById<ImageView>(R.id.imgDetailWeatherIcon).setImageResource(
            WeatherUiMapper.iconRes(weatherData.iconType)
        )
        findViewById<TextView>(R.id.txtMinTempValue).text =
            WeatherUiMapper.formatTemperature(weatherData.minTemperature)
        findViewById<TextView>(R.id.txtMaxTempValue).text =
            WeatherUiMapper.formatTemperature(weatherData.maxTemperature)
        findViewById<TextView>(R.id.txtHumidityValue).text =
            WeatherUiMapper.formatHumidity(weatherData.humidity)
        findViewById<TextView>(R.id.txtWindValue).text =
            WeatherUiMapper.formatWind(weatherData.windSpeed)
        findViewById<TextView>(R.id.txtPressureValue).text =
            WeatherUiMapper.formatPressure(weatherData.pressure)
        findViewById<TextView>(R.id.txtFeelsLikeValue).text =
            WeatherUiMapper.formatTemperature(weatherData.feelsLike)
    }

    private fun Bundle.getWeatherData(key: String): WeatherData? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getSerializable(key, WeatherData::class.java)
        } else {
            @Suppress("DEPRECATION")
            getSerializable(key) as? WeatherData
        }
    }

    private fun android.content.Intent.getWeatherData(key: String): WeatherData? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getSerializableExtra(key, WeatherData::class.java)
        } else {
            @Suppress("DEPRECATION")
            getSerializableExtra(key) as? WeatherData
        }
    }
}
