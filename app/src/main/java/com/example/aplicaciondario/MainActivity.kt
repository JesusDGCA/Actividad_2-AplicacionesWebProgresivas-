package com.example.aplicaciondario

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.aplicaciondario.api.RetrofitClient
import com.example.aplicaciondario.model.WeatherResponse
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private lateinit var cityEditText: EditText
    private lateinit var searchButton: Button
    private lateinit var weatherInfoTextView: TextView

    // Reemplaza "YOUR_API_KEY_HERE" con tu clave de API de OpenWeatherMap.
    private val API_KEY = "179bab0b3826b1a0eb8c9b04b10019bf"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        cityEditText = findViewById(R.id.cityEditText)
        searchButton = findViewById(R.id.searchButton)
        weatherInfoTextView = findViewById(R.id.weatherInfoTextView)

        searchButton.setOnClickListener {
            val city = cityEditText.text.toString()
            if (city.isNotEmpty()) {
                getWeather(city)
            } else {
                weatherInfoTextView.text = "Ingresa el nombre de la ciudad."
            }
        }
    }

    private fun getWeather(city: String) {
        lifecycleScope.launch {
            try {
                val weatherResponse = RetrofitClient.instance.getWeather(city, API_KEY)
                displayWeather(weatherResponse)
            } catch (e: HttpException) {
                weatherInfoTextView.text = "Error: Ciudad no encontrada o solicitud no válida."
            } catch (e: IOException) {
                weatherInfoTextView.text = "Error: Problema de red. Verifique su conexión."
            } catch (e: Exception) {
                weatherInfoTextView.text = "Ocurrio un error inesperado"
            }
        }
    }

    private fun displayWeather(weatherResponse: WeatherResponse) {
        val weatherDescription = weatherResponse.weather[0].description
        val temperature = weatherResponse.main.temp
        val humidity = weatherResponse.main.humidity
        val cityName = weatherResponse.name

        val weatherText = """
            City: $cityName
            Description: $weatherDescription
            Temperature: $temperature°C
            Humidity: $humidity%
        """.trimIndent()

        weatherInfoTextView.text = weatherText
    }
}