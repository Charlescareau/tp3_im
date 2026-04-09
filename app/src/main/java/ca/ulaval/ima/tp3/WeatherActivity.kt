package ca.ulaval.ima.tp3

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.ComponentActivity
import kotlin.concurrent.thread

class WeatherActivity : ComponentActivity() {

    private lateinit var loadingContainer: View
    private lateinit var errorContainer: View
    private lateinit var emptyContainer: View
    private lateinit var contentContainer: View
    private lateinit var errorMessageTextView: TextView
    private lateinit var cityTextView: TextView
    private lateinit var temperatureTextView: TextView
    private lateinit var descriptionTextView: TextView
    private lateinit var observationTextView: TextView
    private lateinit var weatherImageView: ImageView
    private lateinit var detailsButton: Button
    private var latestWeatherData: WeatherData? = null
    private var activeRequestId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_weather)

        bindViews()
        configureActions()

        latestWeatherData = savedInstanceState?.getWeatherData(KEY_WEATHER_DATA)
        if (latestWeatherData != null) {
            showContent(latestWeatherData!!)
        } else {
            fetchWeather()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putSerializable(KEY_WEATHER_DATA, latestWeatherData)
    }

    private fun bindViews() {
        loadingContainer = findViewById(R.id.loadingContainer)
        errorContainer = findViewById(R.id.errorContainer)
        emptyContainer = findViewById(R.id.emptyContainer)
        contentContainer = findViewById(R.id.contentContainer)
        errorMessageTextView = findViewById(R.id.txtErrorMessage)
        cityTextView = findViewById(R.id.txtCityName)
        temperatureTextView = findViewById(R.id.txtTemperature)
        descriptionTextView = findViewById(R.id.txtWeatherDescription)
        observationTextView = findViewById(R.id.txtObservationTime)
        weatherImageView = findViewById(R.id.imgWeatherIcon)
        detailsButton = findViewById(R.id.btnDetails)
    }

    private fun configureActions() {
        findViewById<Button>(R.id.btnRetry).setOnClickListener {
            fetchWeather()
        }

        findViewById<Button>(R.id.btnBackHome).setOnClickListener {
            finish()
        }

        detailsButton.setOnClickListener {
            latestWeatherData?.let { weatherData ->
                startActivity(Intent(this, DetailActivity::class.java).apply {
                    putExtra(KEY_WEATHER_DATA, weatherData)
                })
            }
        }
    }

    private fun fetchWeather() {
        activeRequestId += 1
        val requestId = activeRequestId
        showLoading()

        thread(name = "weather-loader") {
            val result = WeatherService.fetchWeatherForQuebec()

            runOnUiThread {
                if (isDestroyed || requestId != activeRequestId) {
                    return@runOnUiThread
                }

                result.onSuccess { weatherData ->
                    latestWeatherData = weatherData
                    showContent(weatherData)
                }.onFailure { throwable ->
                    latestWeatherData = null
                    val message = throwable.message ?: getString(R.string.unknown_error)
                    if (message.contains("indisponibles", ignoreCase = true) || message.contains("incomplètes", ignoreCase = true)) {
                        showEmpty()
                    } else {
                        showError(message)
                    }
                }
            }
        }
    }

    private fun showLoading() {
        loadingContainer.visibility = View.VISIBLE
        errorContainer.visibility = View.GONE
        emptyContainer.visibility = View.GONE
        contentContainer.visibility = View.GONE
    }

    private fun showError(message: String) {
        loadingContainer.visibility = View.GONE
        errorContainer.visibility = View.VISIBLE
        emptyContainer.visibility = View.GONE
        contentContainer.visibility = View.GONE
        errorMessageTextView.text = message
    }

    private fun showEmpty() {
        loadingContainer.visibility = View.GONE
        errorContainer.visibility = View.GONE
        emptyContainer.visibility = View.VISIBLE
        contentContainer.visibility = View.GONE
    }

    private fun showContent(weatherData: WeatherData) {
        loadingContainer.visibility = View.GONE
        errorContainer.visibility = View.GONE
        emptyContainer.visibility = View.GONE
        contentContainer.visibility = View.VISIBLE

        cityTextView.text = weatherData.cityName
        temperatureTextView.text = WeatherUiMapper.formatTemperature(weatherData.currentTemperature)
        descriptionTextView.text = weatherData.description
        observationTextView.text = getString(
            R.string.observation_prefix,
            WeatherUiMapper.formatObservationTime(weatherData.observationTime)
        )
        weatherImageView.setImageResource(WeatherUiMapper.iconRes(weatherData.iconType))
    }

    private fun Bundle.getWeatherData(key: String): WeatherData? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getSerializable(key, WeatherData::class.java)
        } else {
            @Suppress("DEPRECATION")
            getSerializable(key) as? WeatherData
        }
    }

    companion object {
        const val KEY_WEATHER_DATA = "key_weather_data"
    }
}
