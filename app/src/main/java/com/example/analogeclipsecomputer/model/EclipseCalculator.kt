package com.example.analogeclipsecomputer.model

import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.cos
import kotlin.math.abs

enum class EclipseType(val displayName: String, val isSolar: Boolean) {
    NONE("No Eclipse", false),
    SOLAR_TOTAL("Total Solar Eclipse", true),
    SOLAR_ANNULAR("Annular Solar Eclipse", true),
    SOLAR_PARTIAL("Partial Solar Eclipse", true),
    LUNAR_TOTAL("Total Lunar Eclipse", false),
    LUNAR_PARTIAL("Partial Lunar Eclipse", false),
    LUNAR_PENUMBRAL("Penumbral Lunar Eclipse", false)
}

data class EclipseResult(
    val isEclipse: Boolean,
    val eclipseType: EclipseType,
    val magnitude: Float,         // 0.0 to 1.2
    val durationMinutes: Int,
    val peakTimeStr: String,
    val observerVisibility: Float, // 0.0 to 1.0
    val sunLongitude: Float,       // 0 to 360
    val moonLongitude: Float,      // 0 to 360
    val nodeLongitude: Float,      // 0 to 360
    val moonLatitude: Float        // -5.14 to 5.14
)

object EclipseCalculator {

    private fun degreesToRadians(degrees: Double): Double = degrees * PI / 180.0

    fun calculate(year: Int, dayOfYear: Int, hourOfDay: Float, latitude: Float): EclipseResult {
        // Time parameter t: fractional days since Epoch Jan 1, 2026
        val t = (year - 2026) * 365.2425 + (dayOfYear - 1) + (hourOfDay / 24.0)

        // 1. Sun's mean longitude (moves ~0.985647 degrees per day)
        var sunLong = (280.466 + 0.98564736 * t) % 360.0
        if (sunLong < 0) sunLong += 360.0

        // 2. Moon's mean longitude (moves ~13.176396 degrees per day)
        var moonLong = (125.045 + 13.17639648 * t) % 360.0
        if (moonLong < 0) moonLong += 360.0

        // 3. Longitude of the Moon's ascending node (precesses backward, ~0.0529538 degrees per day)
        var nodeLong = (125.045 - 0.05295377 * t) % 360.0
        if (nodeLong < 0) nodeLong += 360.0

        // 4. Moon's Latitude relative to the Ecliptic
        // Moon's orbital inclination is ~5.14 degrees.
        // Argument of latitude F = moonLong - nodeLong
        val argumentOfLatitude = moonLong - nodeLong
        val moonLat = 5.145 * sin(degreesToRadians(argumentOfLatitude))

        // 5. Check Solar Eclipse (occurs at New Moon, moonLong ≈ sunLong)
        var diffSolar = (moonLong - sunLong) % 360.0
        if (diffSolar < 0) diffSolar += 360.0
        val distSolar = if (diffSolar > 180.0) 360.0 - diffSolar else diffSolar

        // Check Lunar Eclipse (occurs at Full Moon, |moonLong - sunLong| ≈ 180)
        var diffLunar = abs(moonLong - sunLong - 180.0) % 360.0
        if (diffLunar < 0) diffLunar += 360.0
        val distLunar = if (diffLunar > 180.0) 360.0 - diffLunar else diffLunar

        val isSolarWindow = distSolar < 10.0 && abs(moonLat) < 1.6
        val isLunarWindow = distLunar < 10.0 && abs(moonLat) < 1.65

        if (isSolarWindow) {
            // Precise Solar Eclipse classification
            val mag = (1.0 - (distSolar / 10.0) - (abs(moonLat) / 1.6)).coerceIn(0.0, 1.0).toFloat()
            val finalMag = if (mag > 0.01f) mag + 0.15f else 0.0f
            
            val type: EclipseType = when {
                finalMag > 0.85f && abs(moonLat) < 0.35 -> {
                    // Decide if Total or Annular based on orbital eccentricity simulation
                    // Let's use a sin function of time to simulate apogee/perigee
                    val moonDistanceFactor = sin(degreesToRadians(t * 0.113)) // Moon anomaly period
                    if (moonDistanceFactor > 0.0) EclipseType.SOLAR_TOTAL else EclipseType.SOLAR_ANNULAR
                }
                finalMag > 0.10f -> EclipseType.SOLAR_PARTIAL
                else -> EclipseType.NONE
            }

            if (type != EclipseType.NONE) {
                // Calculate duration: maximum ~7.5 minutes (450 seconds) for total, up to 180 mins for whole eclipse
                val duration = (120 + (finalMag * 60)).toInt()

                // Sun's declination: where the shadow center crosses
                val sunDeclination = 23.44 * sin(degreesToRadians(sunLong - 90.0))
                
                // Shadow path latitude estimation (rough center)
                val shadowLat = moonLat * 25.0 + sunDeclination
                
                // Observer visibility
                val latDiff = abs(latitude - shadowLat)
                val visibility = (1.0 - (latDiff / 35.0)).coerceIn(0.0, 1.0).toFloat()

                // Peak time: compute from hourOfDay offset
                val peakHour = (hourOfDay - (distSolar / 13.17).toFloat()).coerceIn(0f, 24f)
                val h = peakHour.toInt()
                val m = ((peakHour - h) * 60).toInt()
                val peakStr = String.format("%02d:%02d UTC", h, m)

                return EclipseResult(
                    isEclipse = true,
                    eclipseType = type,
                    magnitude = finalMag,
                    durationMinutes = duration,
                    peakTimeStr = peakStr,
                    observerVisibility = visibility,
                    sunLongitude = sunLong.toFloat(),
                    moonLongitude = moonLong.toFloat(),
                    nodeLongitude = nodeLong.toFloat(),
                    moonLatitude = moonLat.toFloat()
                )
            }
        } else if (isLunarWindow) {
            // Precise Lunar Eclipse classification
            val mag = (1.0 - (distLunar / 10.0) - (abs(moonLat) / 1.65)).coerceIn(0.0, 1.0).toFloat()
            val finalMag = if (mag > 0.01f) mag + 0.20f else 0.0f

            val type: EclipseType = when {
                finalMag > 0.90f && abs(moonLat) < 0.40 -> EclipseType.LUNAR_TOTAL
                finalMag > 0.40f -> EclipseType.LUNAR_PARTIAL
                finalMag > 0.05f -> EclipseType.LUNAR_PENUMBRAL
                else -> EclipseType.NONE
            }

            if (type != EclipseType.NONE) {
                val duration = (90 + (finalMag * 150)).toInt()

                // Lunar eclipse is visible to the entire night hemisphere of the Earth
                // Night hemisphere is roughly where the Sun is below the horizon
                // Let's assume Sun is below the horizon if hour is between 18:00 and 06:00 local time
                val localHour = hourOfDay
                val sunIsBelow = localHour < 6.0 || localHour > 18.0
                val visibility = if (sunIsBelow) 1.0f else 0.0f

                val peakHour = (hourOfDay - (distLunar / 13.17).toFloat()).coerceIn(0f, 24f)
                val h = peakHour.toInt()
                val m = ((peakHour - h) * 60).toInt()
                val peakStr = String.format("%02d:%02d UTC", h, m)

                return EclipseResult(
                    isEclipse = true,
                    eclipseType = type,
                    magnitude = finalMag.coerceAtMost(1.2f),
                    durationMinutes = duration,
                    peakTimeStr = peakStr,
                    observerVisibility = visibility,
                    sunLongitude = sunLong.toFloat(),
                    moonLongitude = moonLong.toFloat(),
                    nodeLongitude = nodeLong.toFloat(),
                    moonLatitude = moonLat.toFloat()
                )
            }
        }

        // Default: No Eclipse
        return EclipseResult(
            isEclipse = false,
            eclipseType = EclipseType.NONE,
            magnitude = 0.0f,
            durationMinutes = 0,
            peakTimeStr = "--:--",
            observerVisibility = 0.0f,
            sunLongitude = sunLong.toFloat(),
            moonLongitude = moonLong.toFloat(),
            nodeLongitude = nodeLong.toFloat(),
            moonLatitude = moonLat.toFloat()
        )
    }
}
