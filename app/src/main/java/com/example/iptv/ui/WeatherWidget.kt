package com.example.iptv.ui
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iptv.weather.WeatherApi
import com.example.iptv.weather.WeatherInfo

@Composable fun WeatherWidget(modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
  var weather by remember { mutableStateOf<WeatherInfo?>(null) }
  var loading by remember { mutableStateOf(true) }

  LaunchedEffect(Unit) {
    weather = WeatherApi.fetchIrapuato()
    loading = false
  }

  Box(
    Modifier.then(modifier)
      .background(Color(0xFF1E2A38), RoundedCornerShape(16.dp))
      .clickable { onClick() }
      .padding(16.dp)
  ) {
    if (loading) {
      Column {
        Text("Irapuato, Gto.", color = Color.White, style = MaterialTheme.typography.titleMedium)
        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
      }
    } else if (weather == null) {
      Column {
        Text("Irapuato, Gto.", color = Color.White, style = MaterialTheme.typography.titleMedium)
        Text("No pude cargar el clima - revisa internet", color = Color.Gray)
      }
    } else {
      val w = weather!!
      Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text("Irapuato, Gto. 🍓", color = Color.White, style = MaterialTheme.typography.titleMedium)
          Text("Toca para detalle", color = Color.Gray, fontSize = 12.sp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 8.dp)) {
          Text(w.icon, fontSize = 48.sp)
          Column {
            Text("${w.tempC}°", color = Color.White, fontSize = 40.sp)
            Text(w.condition, color = Color.White)
            Text("Sensacion ${w.feelsLikeC}°", color = Color.Gray)
          }
        }
        Text(
          "Max ${w.tempMax}°  •  Min ${w.tempMin}°  •  Humedad ${w.humidity}%  •  Viento ${w.windKmh.toInt()} km/h",
          color = Color.Gray,
          modifier = Modifier.padding(top = 8.dp)
        )
        Text(WeatherApi.outfitTip(w), color = Color(0xFF1DB954), modifier = Modifier.padding(top = 4.dp))
      }
    }
  }
}

@Composable fun WeatherDetailScreen(onBack: () -> Unit) {
  var weather by remember { mutableStateOf<WeatherInfo?>(null) }
  var loading by remember { mutableStateOf(true) }

  LaunchedEffect(Unit) {
    weather = WeatherApi.fetchIrapuato()
    loading = false
  }

  Column(Modifier.fillMaxSize().background(Color(0xFF0B0F14)).padding(32.dp)) {
    Button(onClick = onBack) { Text("Volver") }
    Text("Clima en Irapuato", color = Color.White, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 16.dp))

    if (loading) {
      CircularProgressIndicator(color = Color.White, modifier = Modifier.padding(top = 24.dp))
      return@Column
    }
    if (weather == null) {
      Text("No pude cargar el clima. Revisa tu internet.", color = Color.Gray, modifier = Modifier.padding(top = 16.dp))
      return@Column
    }

    val w = weather!!
    Text("${w.icon}  ${w.tempC}° - ${w.condition}", color = Color.White, fontSize = 48.sp, modifier = Modifier.padding(top = 16.dp))
    Text("Sensacion termica: ${w.feelsLikeC}°", color = Color.White, modifier = Modifier.padding(top = 8.dp))
    Text("Maxima hoy: ${w.tempMax}°  •  Minima hoy: ${w.tempMin}°", color = Color.White)
    Text("Humedad: ${w.humidity}%", color = Color.White)
    Text("Viento: ${w.windKmh.toInt()} km/h", color = Color.White)
    Text(WeatherApi.outfitTip(w), color = Color(0xFF1DB954), modifier = Modifier.padding(top = 16.dp))
    Text("Fuente: Open-Meteo - gratis, sin API key. Se actualiza cada vez que abres la app.", color = Color.Gray, modifier = Modifier.padding(top = 24.dp))
  }
}
