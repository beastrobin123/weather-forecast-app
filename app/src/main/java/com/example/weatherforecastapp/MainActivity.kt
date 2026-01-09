package com.example.weatherforecastapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.weatherforecastapp.data.local.WeatherDatabase
import com.example.weatherforecastapp.data.remote.RetrofitInstance
import com.example.weatherforecastapp.data.repository.WeatherRepository
import com.example.weatherforecastapp.ui.screen.WeatherScreen
import com.example.weatherforecastapp.ui.theme.WeatherForecastTheme
import com.example.weatherforecastapp.ui.viewmodel.WeatherViewModel

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: WeatherViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize dependencies
        val database = WeatherDatabase.getDatabase(applicationContext)
        val repository = WeatherRepository(database.weatherDao(), RetrofitInstance.api)
        viewModel = WeatherViewModel(repository)

        setContent {
            WeatherForecastTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    WeatherScreen(viewModel = viewModel)
                }
            }
        }
    }
}
