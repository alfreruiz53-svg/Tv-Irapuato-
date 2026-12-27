package com.example.iptv.weather
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL

// Clima de Irapuato con Open-Meteo - GRATIS, sin API key
// Irapuato: lat 20.6767, lon -101.3560
data class WeatherInfo(
  val tempC: Int = 0,
  val feelsLikeC: Int = 0,
  val humidity: Int = 0,
  val windKmh: Double = 0.0,
  val condition: String = "",
  val icon: String = "",
  val tempMax: Int = 0,
  val tempMin: Int = 0,
  val city: String = "Irapuato",
  val isDay: Boolean = true,
  val lastUpdated: String = ""
)

object WeatherApi {
  fun conditionFromCode(code: Int, isDay: Boolean = true): Pair<String, String> = when (code) {
    0 -> "Despejado" to if (isDay) "☀️" else "🌙"
    1, 2 -> "Mayormente despejado" to if (isDay) "🌤️" else "🌙"
    3 -> "Nublado" to "☁️"
    45, 48 -> "Niebla" to "🌫️"
    51, 53, 55 -> "Llovizna" to "🌦️"
    61, 63, 65 -> "Lluvia" to "🌧️"
    71, 73, 75, 77 -> "Nieve" to "❄️"
    80, 81, 82 -> "Chubascos" to "🌧️"
    95 -> "Tormenta" to "⛈️"
    96, 99 -> "Tormenta con granizo" to "⛈️"
    else -> "Despejado" to "☀️"
  }

  suspend fun fetchIrapuato(): WeatherInfo? = withContext(Dispatchers.IO) {
    try {
      val url = "https://api.open-meteo.com/v1/forecast?latitude=20.6767&longitude=-101.3560&current=temperature_2m,relative_humidity_2m,apparent_temperature,is_day,weather_code,wind_speed_10m&daily=temperature_2m_max,temperature_2m_min&timezone=America%2FMexico_City&forecast_days=1"
      val json = JSONObject(URL(url).readText())
      val cur = json.getJSONObject("current")
      val daily = json.getJSONObject("daily")
      val code = cur.getInt("weather_code")
      val isDay = cur.getInt("is_day") == 1
      val (cond, icon) = conditionFromCode(code, isDay)
      WeatherInfo(
        tempC = cur.getDouble("temperature_2m").toInt(),
        feelsLikeC = cur.getDouble("apparent_temperature").toInt(),
        humidity = cur.getInt("relative_humidity_2m"),
        windKmh = cur.getDouble("wind_speed_10m"),
        condition = cond, icon = icon,
        tempMax = daily.getJSONArray("temperature_2m_max").getDouble(0).toInt(),
        tempMin = daily.getJSONArray("temperature_2m_min").getDouble(0).toInt(),
        isDay = isDay,
        lastUpdated = cur.getString("time")
      )
    } catch (e: Exception) { null }
  }

  fun outfitTip(w: WeatherInfo): String = when {
    w.tempC < 10 -> "Hace frio - chamarra gruesa 🧥"
    w.tempC < 18 -> "Fresco - chamarra ligera 🧥"
    w.tempC < 25 -> "Clima rico - playera, lleva sueter por si acaso 👕"
    else -> "Hace calor - ropa ligera y agua 🧢💧"
  }
}
