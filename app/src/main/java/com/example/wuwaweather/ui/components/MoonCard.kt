package com.example.wuwaweather.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.wuwaweather.astro.Moon
import com.example.wuwaweather.data.CurrentWeather
import com.example.wuwaweather.data.WeatherRepository
import com.example.wuwaweather.i18n.Text
import com.example.wuwaweather.i18n.tr
import com.example.wuwaweather.ui.theme.Velora
import java.time.Instant
import java.time.ZoneOffset
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt

/** Moonrise, moonset, today's phase and the next Purnima (full moon) and Amavasya (new moon). */
@Composable
fun MoonCard(c: CurrentWeather, modifier: Modifier = Modifier) {
    val tz = c.tzOffsetSeconds
    val today = Instant.now().atOffset(ZoneOffset.ofTotalSeconds(tz)).toLocalDate()
    val day = remember(today, c.lat, c.lon) { Moon.day(today, c.lat, c.lon, tz) }
    val now = System.currentTimeMillis()
    val (illum, phase) = remember(now / 600_000) { Moon.illumination(now) }   // refresh every ~10 min
    val nextFull = remember(today) { Moon.nextFullMoon(now) }
    val nextNew = remember(today) { Moon.nextNewMoon(now) }
    fun time(ms: Long?) = ms?.let { WeatherRepository.format(it / 1000, tz, "h:mm a") } ?: "—"
    fun date(ms: Long) = WeatherRepository.format(ms / 1000, tz, "EEE, d MMM")

    GlassCard(modifier.fillMaxWidth(), title = tr("Moon", "চাঁদ")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MoonPhaseIcon(phase, Modifier.size(64.dp))
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(phaseName(phase), style = MaterialTheme.typography.titleMedium, color = Velora.TextPrimary, fontWeight = FontWeight.SemiBold)
                Text(tr("${(illum * 100).roundToInt()}% illuminated", "${(illum * 100).roundToInt()}% আলোকিত"),
                    style = MaterialTheme.typography.labelSmall, color = Velora.TextSecondary)
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Info(tr("Moonrise", "চন্দ্রোদয়"), time(day.rise))
            Info(tr("Moonset", "চন্দ্রাস্ত"), time(day.set), end = true)
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Info(tr("Next Purnima (full moon)", "পরবর্তী পূর্ণিমা"), date(nextFull))
            Info(tr("Next Amavasya (new moon)", "পরবর্তী অমাবস্যা"), date(nextNew), end = true)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            tr("Calculated on your phone; rise/set within a few minutes.", "আপনার ফোনেই হিসাব করা; উদয়/অস্তের সময় কয়েক মিনিট এদিক-ওদিক হতে পারে।"),
            style = MaterialTheme.typography.labelSmall, color = Velora.TextTertiary
        )
    }
}

@Composable
private fun Info(label: String, value: String, end: Boolean = false) {
    Column(horizontalAlignment = if (end) Alignment.End else Alignment.Start) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Velora.TextTertiary)
        Text(value, style = MaterialTheme.typography.titleMedium, color = Velora.TextPrimary)
    }
}

fun phaseName(phase: Double): String = when {
    phase < 0.03 || phase > 0.97 -> tr("New moon (Amavasya)", "অমাবস্যা")
    phase < 0.22 -> tr("Waxing crescent", "শুক্লপক্ষ · বাড়ন্ত চাঁদ")
    phase < 0.28 -> tr("First quarter", "শুক্লপক্ষ · অর্ধচন্দ্র")
    phase < 0.47 -> tr("Waxing gibbous", "শুক্লপক্ষ · প্রায় পূর্ণ")
    phase < 0.53 -> tr("Full moon (Purnima)", "পূর্ণিমা")
    phase < 0.72 -> tr("Waning gibbous", "কৃষ্ণপক্ষ · ক্ষয়িষ্ণু")
    phase < 0.78 -> tr("Last quarter", "কৃষ্ণপক্ষ · অর্ধচন্দ্র")
    else -> tr("Waning crescent", "কৃষ্ণপক্ষ · সরু চাঁদ")
}

/** Draws the moon with its lit part for a phase (0 new → 0.5 full → 1 new). */
@Composable
fun MoonPhaseIcon(phase: Double, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val r = size.minDimension / 2
        val c = Offset(size.width / 2, size.height / 2)
        drawCircle(Color(0x33FFFFFF), r, c)
        val waxing = phase < 0.5
        val k = cos(2 * Math.PI * phase).toFloat()     // 1 at new, -1 at full
        val rx = r * abs(k)
        val circle = Rect(c.x - r, c.y - r, c.x + r, c.y + r)
        val ellipse = Rect(c.x - rx, c.y - r, c.x + rx, c.y + r)
        val lit = Path().apply {
            moveTo(c.x, c.y - r)
            // Lit limb: right half while waxing, left half while waning
            arcTo(circle, -90f, if (waxing) 180f else -180f, false)
            // Terminator back to the top
            val sweep = when {
                waxing && k > 0 -> -180f    // crescent: bulges toward the lit side
                waxing -> 180f              // gibbous
                k > 0 -> 180f
                else -> -180f
            }
            arcTo(ellipse, 90f, sweep, false)
            close()
        }
        drawPath(lit, Color(0xFFF3EFD9))
    }
}

@Suppress("unused")
private val keepSize = Size.Zero
