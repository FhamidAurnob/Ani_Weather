package com.example.wuwaweather.astro

import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/** Moon rise/set (epoch millis, null if it doesn't rise or set that day) and phase info. */
data class MoonDay(
    val rise: Long?,
    val set: Long?,
    val illumination: Double,   // 0..1
    val phase: Double           // 0 = new, 0.25 first quarter, 0.5 full, 0.75 last quarter
)

/**
 * Moon position, rise/set and phase, calculated on the phone (algorithm after SunCalc by
 * V. Agafonkin / "Astronomical Algorithms"). Accurate to a few minutes — good for a weather app.
 */
object Moon {
    private const val RAD = PI / 180
    private const val DAY_MS = 86_400_000.0
    private const val J1970 = 2440588.0
    private const val J2000 = 2451545.0
    private val E = RAD * 23.4397

    private fun toDays(ms: Long) = ms / DAY_MS - 0.5 + J1970 - J2000
    private fun rightAscension(l: Double, b: Double) = atan2(sin(l) * cos(E) - tan(b) * sin(E), cos(l))
    private fun declination(l: Double, b: Double) = asin(sin(b) * cos(E) + cos(b) * sin(E) * sin(l))
    private fun altitude(h: Double, phi: Double, dec: Double) = asin(sin(phi) * sin(dec) + cos(phi) * cos(dec) * cos(h))
    private fun siderealTime(d: Double, lw: Double) = RAD * (280.16 + 360.9856235 * d) - lw
    private fun refraction(h0: Double): Double {
        val h = if (h0 < 0) 0.0 else h0
        return 0.0002967 / tan(h + 0.00312536 / (h + 0.08901179))
    }

    private class Coords(val ra: Double, val dec: Double, val dist: Double)

    private fun sunCoords(d: Double): Coords {
        val m = RAD * (357.5291 + 0.98560028 * d)
        val c = RAD * (1.9148 * sin(m) + 0.02 * sin(2 * m) + 0.0003 * sin(3 * m))
        val l = m + c + RAD * 102.9372 + PI
        return Coords(rightAscension(l, 0.0), declination(l, 0.0), 149598000.0)
    }

    private fun moonCoords(d: Double): Coords {
        val l0 = RAD * (218.316 + 13.176396 * d)
        val m = RAD * (134.963 + 13.064993 * d)
        val f = RAD * (93.272 + 13.229350 * d)
        val l = l0 + RAD * 6.289 * sin(m)
        val b = RAD * 5.128 * sin(f)
        val dt = 385001 - 20905 * cos(m)
        return Coords(rightAscension(l, b), declination(l, b), dt)
    }

    private fun moonAltitude(ms: Long, lat: Double, lon: Double): Double {
        val lw = RAD * -lon
        val phi = RAD * lat
        val d = toDays(ms)
        val c = moonCoords(d)
        val h = siderealTime(d, lw) - c.ra
        val alt = altitude(h, phi, c.dec)
        return alt + refraction(alt)
    }

    /** Illuminated fraction and phase (0..1) at a moment. */
    fun illumination(ms: Long): Pair<Double, Double> {
        val d = toDays(ms)
        val s = sunCoords(d)
        val m = moonCoords(d)
        val phi = acos(sin(s.dec) * sin(m.dec) + cos(s.dec) * cos(m.dec) * cos(s.ra - m.ra))
        val inc = atan2(s.dist * sin(phi), m.dist - s.dist * cos(phi))
        val angle = atan2(cos(s.dec) * sin(s.ra - m.ra), sin(s.dec) * cos(m.dec) - cos(s.dec) * sin(m.dec) * cos(s.ra - m.ra))
        val fraction = (1 + cos(inc)) / 2
        val phase = 0.5 + 0.5 * inc * (if (angle < 0) -1 else 1) / PI
        return fraction to phase
    }

    /** Rise/set on a local calendar day for a place (tzOffsetSeconds = the place's UTC offset). */
    fun day(date: LocalDate, lat: Double, lon: Double, tzOffsetSeconds: Int): MoonDay {
        val start = date.toEpochDay() * 86_400_000L - tzOffsetSeconds * 1000L
        val hc = 0.133 * RAD
        fun alt(hours: Double) = moonAltitude(start + (hours * 3_600_000).toLong(), lat, lon) - hc
        var h0 = alt(0.0)
        var rise: Double? = null
        var set: Double? = null
        var i = 1
        while (i <= 24) {
            val h1 = alt(i.toDouble())
            val h2 = alt(i + 1.0)
            val a = (h0 + h2) / 2 - h1
            val b = (h2 - h0) / 2
            val xe = -b / (2 * a)
            val ye = (a * xe + b) * xe + h1
            val disc = b * b - 4 * a * h1
            var roots = 0
            var x1 = 0.0
            var x2 = 0.0
            if (disc >= 0) {
                val dx = sqrt(disc) / (abs(a) * 2)
                x1 = xe - dx
                x2 = xe + dx
                if (abs(x1) <= 1) roots++
                if (abs(x2) <= 1) roots++
                if (x1 < -1) x1 = x2
            }
            if (roots == 1) {
                if (h0 < 0) rise = i + x1 else set = i + x1
            } else if (roots == 2) {
                rise = i + if (ye < 0) x2 else x1
                set = i + if (ye < 0) x1 else x2
            }
            if (rise != null && set != null) break
            h0 = h2
            i += 2
        }
        fun toMs(h: Double?) = h?.takeIf { it in 0.0..24.0 }?.let { start + (it * 3_600_000).toLong() }
        val (fraction, phase) = illumination(start + 12 * 3_600_000L)
        return MoonDay(toMs(rise), toMs(set), fraction, phase)
    }

    /** Next full moon (Purnima) after [fromMs], epoch millis. */
    fun nextFullMoon(fromMs: Long): Long = nextPhase(fromMs, full = true)

    /** Next new moon (Amavasya) after [fromMs], epoch millis. */
    fun nextNewMoon(fromMs: Long): Long = nextPhase(fromMs, full = false)

    private fun nextPhase(fromMs: Long, full: Boolean): Long {
        val years = (fromMs / DAY_MS) / 365.25 + 1970.0
        var k = kotlin.math.floor((years - 2000.0) * 12.3685) - 1
        repeat(6) {
            val t = phaseTime(k + if (full) 0.5 else 0.0, full)
            if (t > fromMs) return t
            k += 1
        }
        return phaseTime(k + if (full) 0.5 else 0.0, full)
    }

    /** True new/full moon time (Meeus, Astronomical Algorithms ch. 49), epoch millis. Accurate to ~1–2 min. */
    private fun phaseTime(k: Double, full: Boolean): Long {
        val t = k / 1236.85
        val t2 = t * t
        val t3 = t2 * t
        val t4 = t3 * t
        var jde = 2451550.09766 + 29.530588861 * k + 0.00015437 * t2 - 0.000000150 * t3 + 0.00000000073 * t4
        val e = 1 - 0.002516 * t - 0.0000074 * t2
        val m = RAD * (2.5534 + 29.10535670 * k - 0.0000014 * t2 - 0.00000011 * t3)
        val mp = RAD * (201.5643 + 385.81693528 * k + 0.0107582 * t2 + 0.00001238 * t3 - 0.000000058 * t4)
        val f = RAD * (160.7108 + 390.67050284 * k - 0.0016118 * t2 - 0.00000227 * t3 + 0.000000011 * t4)
        val om = RAD * (124.7746 - 1.56375588 * k + 0.0020672 * t2 + 0.00000215 * t3)
        val c1 = if (full) -0.40614 else -0.40720
        val c2 = if (full) 0.17302 else 0.17241
        val c3 = if (full) 0.01614 else 0.01608
        val c4 = if (full) 0.01043 else 0.01039
        val c5 = if (full) 0.00734 else 0.00739
        val c6 = if (full) -0.00515 else -0.00514
        val c7 = if (full) 0.00209 else 0.00208
        jde += c1 * sin(mp) + c2 * e * sin(m) + c3 * sin(2 * mp) + c4 * sin(2 * f) +
            c5 * e * sin(mp - m) + c6 * e * sin(mp + m) + c7 * e * e * sin(2 * m) -
            0.00111 * sin(mp - 2 * f) - 0.00057 * sin(mp + 2 * f) + 0.00056 * e * sin(2 * mp + m) -
            0.00042 * sin(3 * mp) + 0.00042 * e * sin(m + 2 * f) + 0.00038 * e * sin(m - 2 * f) -
            0.00024 * e * sin(2 * mp - m) - 0.00017 * sin(om) - 0.00007 * sin(mp + 2 * m) +
            0.00004 * sin(2 * mp - 2 * f) + 0.00004 * sin(3 * m) + 0.00003 * sin(mp + m - 2 * f) +
            0.00003 * sin(2 * mp + 2 * f) - 0.00003 * sin(mp + m + 2 * f) + 0.00003 * sin(mp - m + 2 * f) -
            0.00002 * sin(mp - m - 2 * f) - 0.00002 * sin(3 * mp + m) + 0.00002 * sin(4 * mp)
        // Main planetary corrections
        val a1 = RAD * (299.77 + 0.107408 * k - 0.009173 * t2)
        val a2 = RAD * (251.88 + 0.016321 * k)
        val a3 = RAD * (251.83 + 26.651886 * k)
        val a4 = RAD * (349.42 + 36.412478 * k)
        val a5 = RAD * (84.66 + 18.206239 * k)
        jde += 0.000325 * sin(a1) + 0.000165 * sin(a2) + 0.000164 * sin(a3) + 0.000126 * sin(a4) + 0.000110 * sin(a5)
        // JDE (terrestrial time) → UTC, ΔT ≈ 69 s
        return ((jde - 2440587.5) * DAY_MS).toLong() - 69_000L
    }
}
