package com.example.analogeclipsecomputer.ui.temperature

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TemperatureViewModel : ViewModel() {
    private val _celsius = MutableStateFlow(20.0f)
    val celsius: StateFlow<Float> = _celsius.asStateFlow()

    private val _fahrenheit = MutableStateFlow(68.0f)
    val fahrenheit: StateFlow<Float> = _fahrenheit.asStateFlow()

    fun updateCelsius(value: Float) {
        val clamped = value.coerceIn(-50.0f, 100.0f)
        _celsius.value = clamped
        _fahrenheit.value = clamped * 1.8f + 32.0f
    }

    fun updateFahrenheit(value: Float) {
        val clamped = value.coerceIn(-58.0f, 212.0f)
        _fahrenheit.value = clamped
        _celsius.value = (clamped - 32.0f) / 1.8f
    }
}
