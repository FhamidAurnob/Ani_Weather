package com.example.wuwaweather.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wuwaweather.BuildConfig
import com.example.wuwaweather.i18n.Text
import com.example.wuwaweather.i18n.tr
import com.example.wuwaweather.ui.components.GlassCard
import com.example.wuwaweather.ui.theme.Manrope
import com.example.wuwaweather.ui.theme.Velora

/** About Velora: version, developer, features, data sources, calculations and privacy. */
@Composable
fun AboutContent() {
    val context = LocalContext.current
    fun open(url: String) = runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }

    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Brand
        Column(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("VELORA", fontFamily = Manrope, fontWeight = FontWeight.ExtraLight, fontSize = 36.sp, letterSpacing = 10.sp, color = Velora.TextPrimary)
            Text("W E A T H E R", fontFamily = Manrope, fontWeight = FontWeight.SemiBold, fontSize = 10.sp, letterSpacing = 3.sp, color = Velora.Accent)
            Spacer(Modifier.height(10.dp))
            Text(
                tr("Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})", "সংস্করণ ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"),
                style = MaterialTheme.typography.labelSmall, color = Velora.TextSecondary
            )
        }

        GlassCard(Modifier.fillMaxWidth(), title = tr("Developer", "ডেভেলপার")) {
            Text("Fhamid Mottaki Aurnob", style = MaterialTheme.typography.titleMedium, color = Velora.TextPrimary)
            Text(tr("Designed and built in Dhaka, Bangladesh", "ঢাকা, বাংলাদেশে ডিজাইন ও তৈরি"), style = MaterialTheme.typography.bodyMedium, color = Velora.TextSecondary)
            Spacer(Modifier.height(8.dp))
            Link(tr("Source code on GitHub ↗", "GitHub-এ সোর্স কোড ↗")) { open("https://github.com/FhamidAurnob/Ani_Weather") }
        }

        GlassCard(Modifier.fillMaxWidth(), title = tr("What's inside", "যা যা আছে")) {
            listOf(
                tr("Live animated skies or realistic video backgrounds", "লাইভ অ্যানিমেটেড আকাশ বা বাস্তবধর্মী ভিডিও ব্যাকগ্রাউন্ড"),
                tr("10-day forecast, 2-hour rain nowcast, air quality, UV, moon", "১০ দিনের পূর্বাভাস, ২ ঘণ্টার বৃষ্টি, বায়ুর মান, ইউভি, চাঁদ"),
                tr("Wind, storm and cyclone maps; worldwide earthquakes", "বাতাস, ঝড় ও ঘূর্ণিঝড়ের মানচিত্র; বিশ্বজুড়ে ভূমিকম্প"),
                tr("Prayer times, Adhan, Qibla, Hijri & Bangla calendar", "নামাজের সময়, আজান, কিবলা, হিজরি ও বাংলা ক্যালেন্ডার"),
                tr("Rain, storm, heat, cyclone and earthquake alerts", "বৃষ্টি, ঝড়, গরম, ঘূর্ণিঝড় ও ভূমিকম্পের সতর্কতা"),
            ).forEach { Text("•  $it", style = MaterialTheme.typography.bodyMedium, color = Velora.TextPrimary, modifier = Modifier.padding(vertical = 2.dp)) }
        }

        GlassCard(Modifier.fillMaxWidth(), title = tr("Data sources", "তথ্যের উৎস")) {
            Source("OpenWeather", tr("Current weather, 5-day forecast, air quality, city search", "বর্তমান আবহাওয়া, পূর্বাভাস, বায়ুর মান, শহর খোঁজা")) { open("https://openweathermap.org") }
            Source("Open-Meteo", tr("10-day forecast, UV, rain nowcast, storm and heat signals", "১০ দিনের পূর্বাভাস, ইউভি, বৃষ্টি, ঝড় ও গরমের তথ্য")) { open("https://open-meteo.com") }
            Source("USGS", tr("Earthquakes worldwide", "বিশ্বজুড়ে ভূমিকম্প")) { open("https://earthquake.usgs.gov") }
            Source("GDACS", tr("Tropical cyclones (UN / European Commission)", "ঘূর্ণিঝড় (জাতিসংঘ / ইউরোপীয় কমিশন)")) { open("https://www.gdacs.org") }
            Source("Windy · earth.nullschool.net", tr("Live wind and weather maps", "লাইভ বাতাস ও আবহাওয়ার মানচিত্র")) { open("https://www.windy.com") }
        }

        GlassCard(Modifier.fillMaxWidth(), title = tr("Calculated on your phone", "আপনার ফোনেই হিসাব")) {
            listOf(
                tr("Prayer times: astronomical method (Karachi, MWL, ISNA, Egypt, Umm al-Qura), Hanafi or Shafi'i Asr",
                    "নামাজের সময়: জ্যোতির্বিজ্ঞান পদ্ধতি (করাচি, MWL, ISNA, মিশর, উম্মুল কুরা), হানাফি বা শাফেয়ি আসর"),
                tr("Hijri dates: Umm al-Qura calendar with a local moon-sighting adjustment", "হিজরি তারিখ: উম্মুল কুরা ক্যালেন্ডার, স্থানীয় চাঁদ দেখা অনুযায়ী সমন্বয়"),
                tr("Bangla dates: Bangladesh's revised national calendar (2019)", "বাংলা তারিখ: বাংলাদেশের সংশোধিত জাতীয় ক্যালেন্ডার (২০১৯)"),
                tr("Moon phases: Meeus, Astronomical Algorithms", "চাঁদের কলা: মিউস, অ্যাস্ট্রোনমিক্যাল অ্যালগরিদমস"),
            ).forEach { Text("•  $it", style = MaterialTheme.typography.bodyMedium, color = Velora.TextPrimary, modifier = Modifier.padding(vertical = 2.dp)) }
            Spacer(Modifier.height(6.dp))
            Text(
                tr("Lunar dates and forecasts are estimates. For official cyclone signals follow BMD; for Eid and Ramadan follow the national moon-sighting committee.",
                    "চান্দ্র তারিখ ও পূর্বাভাস আনুমানিক। ঘূর্ণিঝড়ের সরকারি সংকেতের জন্য আবহাওয়া অধিদপ্তর এবং ঈদ ও রমজানের জন্য জাতীয় চাঁদ দেখা কমিটি অনুসরণ করুন।"),
                style = MaterialTheme.typography.labelSmall, color = Velora.TextTertiary
            )
        }

        GlassCard(Modifier.fillMaxWidth(), title = tr("Privacy", "গোপনীয়তা")) {
            Text(
                tr("No account, ads or tracking. Your location is only sent to the weather services above to get your forecast. Notes, settings and prayer alerts stay on your phone.",
                    "কোনো অ্যাকাউন্ট, বিজ্ঞাপন বা ট্র্যাকিং নেই। আপনার অবস্থান শুধু পূর্বাভাস পেতে উপরের আবহাওয়া সেবাগুলোতে পাঠানো হয়। নোট, সেটিংস ও নামাজের অ্যালার্ট আপনার ফোনেই থাকে।"),
                style = MaterialTheme.typography.bodyMedium, color = Velora.TextPrimary
            )
        }

        GlassCard(Modifier.fillMaxWidth(), title = tr("Credits", "কৃতজ্ঞতা")) {
            Text(tr("Manrope typeface · SIL Open Font License", "ম্যানরোপ ফন্ট · SIL Open Font License"), style = MaterialTheme.typography.bodyMedium, color = Velora.TextPrimary)
            Text(tr("Built with Kotlin and Jetpack Compose", "Kotlin ও Jetpack Compose দিয়ে তৈরি"), style = MaterialTheme.typography.bodyMedium, color = Velora.TextSecondary)
        }
    }
}

@Composable
private fun Source(name: String, what: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(name, style = MaterialTheme.typography.bodyLarge, color = Velora.TextPrimary)
            Text(what, style = MaterialTheme.typography.labelSmall, color = Velora.TextSecondary)
        }
        Spacer(Modifier.width(8.dp))
        Text("↗", color = Velora.TextTertiary)
    }
}

@Composable
private fun Link(text: String, onClick: () -> Unit) {
    Text(
        text, style = MaterialTheme.typography.labelLarge, color = Velora.Accent,
        modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onClick).padding(vertical = 4.dp)
    )
}
