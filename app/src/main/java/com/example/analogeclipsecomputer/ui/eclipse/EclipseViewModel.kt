package com.example.analogeclipsecomputer.ui.eclipse

import androidx.lifecycle.ViewModel
import com.example.analogeclipsecomputer.model.EclipseCalculator
import com.example.analogeclipsecomputer.model.EclipseResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class EclipseViewModel : ViewModel() {
    private val _year = MutableStateFlow(2026)
    val year: StateFlow<Int> = _year.asStateFlow()

    private val _dayOfYear = MutableStateFlow(148) // Default: May 28 (day 148)
    val dayOfYear: StateFlow<Int> = _dayOfYear.asStateFlow()

    private val _hourOfDay = MutableStateFlow(12.0f) // Midday
    val hourOfDay: StateFlow<Float> = _hourOfDay.asStateFlow()

    private val _latitude = MutableStateFlow(0.0f) // Equator
    val latitude: StateFlow<Float> = _latitude.asStateFlow()

    private val _eclipseResult = MutableStateFlow(
        EclipseCalculator.calculate(2026, 148, 12.0f, 0.0f)
    )
    val eclipseResult: StateFlow<EclipseResult> = _eclipseResult.asStateFlow()

    fun updateYear(value: Int) {
        _year.value = value.coerceIn(2026, 2046) // Calculate for the next 20 years
        recalculate()
    }

    fun updateDayOfYear(value: Int) {
        // Handle circular wrap of days
        var day = value
        if (day > 365) day = 1
        if (day < 1) day = 365
        _dayOfYear.value = day
        recalculate()
    }

    fun updateHourOfDay(value: Float) {
        // Handle circular wrap of hours
        var hour = value
        if (hour >= 24f) hour = 0f
        if (hour < 0f) hour = 23.9f
        _hourOfDay.value = hour
        recalculate()
    }

    fun updateLatitude(value: Float) {
        _latitude.value = value.coerceIn(-90.0f, 90.0f)
        recalculate()
    }

    private fun recalculate() {
        _eclipseResult.value = EclipseCalculator.calculate(
            _year.value,
            _dayOfYear.value,
            _hourOfDay.value,
            _latitude.value
        )
    }
}
