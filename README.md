<div align="center">

# ⛅ Velora Weather (Ani Weather)

**A beautiful Android weather app whose animated sky changes with the weather outside, plus storm, earthquake and prayer-time tools for Bangladesh and beyond.**

![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Lottie](https://img.shields.io/badge/Lottie-animations-00DDB3?style=flat-square&logo=airbnb&logoColor=white)
![Media3](https://img.shields.io/badge/Media3-ExoPlayer-FF6F00?style=flat-square&logo=android&logoColor=white)
![Retrofit](https://img.shields.io/badge/Retrofit-48B983?style=flat-square&logo=square&logoColor=white)
![WorkManager](https://img.shields.io/badge/WorkManager-alerts-3DDC84?style=flat-square&logo=android&logoColor=white)
![Glance](https://img.shields.io/badge/Glance-home%20widget-4285F4?style=flat-square&logo=android&logoColor=white)
![minSdk](https://img.shields.io/badge/minSdk-28-3DDC84?style=flat-square&logo=android&logoColor=white)
![English | বাংলা](https://img.shields.io/badge/Language-English%20%7C%20%E0%A6%AC%E0%A6%BE%E0%A6%82%E0%A6%B2%E0%A6%BE-F59E0B?style=flat-square)

</div>

## ✨ Features

### 🌤️ Weather that feels alive
- **Animated skies:** a live, code-drawn sky or realistic video backgrounds for clear, cloudy, drizzle, rain, snow and thunder, each with day and night versions
- **Lottie weather icons** for sun, cloud, rain, snow, thunder and moon
- Current conditions, hourly and **5-day forecast**, air quality, UV and detail cards on frosted-glass panels
- **Rain nowcast:** "rain starting at 4:15 PM" style summaries from minute-level precipitation data
- City search, saved home location and offline cache
- **Home-screen widget** built with Jetpack Glance

### 🚨 Alerts
- Notifications for **heavy rain, thunderstorms, strong wind, heat, cyclones and earthquakes**
- A daily **morning weather briefing**
- A reliability check that walks you through battery-optimisation settings so alerts arrive on time

### 🌀 Storms, quakes and maps
- **Worldwide earthquakes** from USGS, with background checks for nearby quakes
- **Tropical cyclone tracking** from GDACS (UN / European Commission)
- Live **wind and weather maps** (Windy and earth.nullschool.net)

### 🕌 Prayer & calendar
- **Prayer times** calculated on the phone (Karachi, MWL, ISNA, Egypt, Umm al-Qura; Hanafi or Shafi'i Asr) with optional **Adhan**
- **Qibla compass**
- **Hijri** (Umm al-Qura with local moon-sighting adjustment) and **Bangla** (2019 national calendar) dates, with personal notes
- **Moon phases** using Meeus' *Astronomical Algorithms*

### 🌐 Bilingual
- Full **English and Bangla** interface

## 🧱 Tech stack

| Layer | Technology |
|---|---|
| UI | Kotlin, Jetpack Compose, Material 3, Lottie, Media3 ExoPlayer (video skies) |
| Architecture | ViewModel, Kotlin Coroutines, repositories, local cache |
| Networking | Retrofit + Gson |
| Background work | WorkManager (alerts, briefing, quake checks), exact alarms, foreground service (Adhan) |
| Location | Google Play Services fused location |
| Widget | Jetpack Glance |

## 📡 Data sources

[OpenWeatherMap](https://openweathermap.org) · [Open-Meteo](https://open-meteo.com) · [USGS Earthquakes](https://earthquake.usgs.gov) · [GDACS](https://www.gdacs.org) · [Windy](https://www.windy.com) · [earth.nullschool.net](https://earth.nullschool.net) · [Bangladesh Meteorological Department](https://bmd.gov.bd)

## 🚀 Getting started

1. Get a free API key from [OpenWeatherMap](https://openweathermap.org/api).
2. Add it to `local.properties` in the project root:
   ```properties
   OPENWEATHER_API_KEY=your_key_here
   ```
3. Open the project in **Android Studio**, let Gradle sync, and press **Run ▶**.

## 👤 Author

**Fhamid Mottaki Aurnob** · Designed and built in Dhaka, Bangladesh
[Portfolio](https://fhamid.netlify.app) · [LinkedIn](https://www.linkedin.com/in/fhamid-aurnob-115a8915a) · [GitHub](https://github.com/FhamidAurnob)
