package com.example.analogeclipsecomputer.ui.temperature

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.PI

/**
 * Real-dimension gear train for °C ↔ °F conversion
 * 
 * Gear Ratios (chosen for realistic mechanical advantage):
 * - Celsius Gear:     60 teeth (driver)
 * - Idler Gear:       30 teeth (intermediate, reverses direction)
 * - Fahrenheit Gear: 108 teeth (driven) → 1.8x ratio matches the 9/5 conversion factor
 * 
 * This gives a true mechanical linkage instead of arbitrary dials.
 */
object ThermoGearSpecs {
    const val C_TEETH = 60
    const val IDLER_TEETH = 30
    const val F_TEETH = 108
    
    // Rotation ratio (F gear rotates 1.8x faster than C gear for the same temperature change)
    const val GEAR_RATIO = F_TEETH.toFloat() / C_TEETH.toFloat() // 1.8
    
    // Base radii (in dp) for visual consistency
    const val C_GEAR_RADIUS_DP = 92f
    const val IDLER_RADIUS_DP = 46f
    const val F_GEAR_RADIUS_DP = 110f
}

class TemperatureViewModel : ViewModel() {
    private val _celsius = MutableStateFlow(20.0f)
    val celsius: StateFlow<Float> = _celsius.asStateFlow()

    private val _fahrenheit = MutableStateFlow(68.0f)
    val fahrenheit: StateFlow<Float> = _fahrenheit.asStateFlow()

    // Real gear rotation angles (in degrees) for the visible mechanism
    private val _cGearRotation = MutableStateFlow(0f)
    val cGearRotation: StateFlow<Float> = _cGearRotation.asStateFlow()

    private val _fGearRotation = MutableStateFlow(0f)
    val fGearRotation: StateFlow<Float> = _fGearRotation.asStateFlow()

    private val _idlerRotation = MutableStateFlow(0f)
    val idlerRotation: StateFlow<Float> = _idlerRotation.asStateFlow()

    fun updateCelsius(value: Float) {
        val clamped = value.coerceIn(-50.0f, 100.0f)
        _celsius.value = clamped
        _fahrenheit.value = clamped * 1.8f + 32.0f
        updateGearRotations(clamped)
    }

    fun updateFahrenheit(value: Float) {
        val clamped = value.coerceIn(-58.0f, 212.0f)
        _fahrenheit.value = clamped
        _celsius.value = (clamped - 32.0f) / 1.8f
        updateGearRotations(_celsius.value)
    }

    private fun updateGearRotations(celsiusValue: Float) {
        // Map Celsius range to gear rotation (270° span for visual dial)
        val cFraction = (celsiusValue + 50f) / 150f
        val cRotation = -135f + cFraction * 270f
        
        _cGearRotation.value = cRotation
        
        // Fahrenheit gear rotates 1.8x due to tooth ratio
        val fFraction = (_fahrenheit.value + 58f) / 270f
        val fRotation = -135f + fFraction * 270f
        _fGearRotation.value = fRotation
        
        // Idler gear rotates opposite direction (real mechanical behavior)
        _idlerRotation.value = -cRotation * (ThermoGearSpecs.C_TEETH.toFloat() / ThermoGearSpecs.IDLER_TEETH)
    }
}