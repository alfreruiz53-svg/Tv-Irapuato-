package com.example.iptv.ui
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.iptv.audio.EqPresets

@Composable fun EqualizerScreen(vm: MainViewModel, onBack: () -> Unit) {
  val state by vm.state.collectAsState()
  var selected by remember { mutableStateOf(state.eqPresetName.ifEmpty { "Plano" }) }
  var nightMode by remember { mutableStateOf(state.nightMode) }
  var customBands by remember { mutableStateOf<List<Short>>(listOf(0, 0, 0, 0, 0)) }
  val freqs = listOf("60 Hz", "230 Hz", "910 Hz", "3.6 kHz", "14 kHz")

  Column(Modifier.fillMaxSize().background(Color(0xFF0B0F14)).padding(24.dp)) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      Button(onClick = onBack) { Text("Volver") }
      Text("Ecualizador", color = Color.White, style = MaterialTheme.typography.headlineMedium)
    }
    Text("Ajusta el sonido para modo radio, fiesta o noche.", color = Color.Gray, modifier = Modifier.padding(vertical = 8.dp))
    Text("Presets:", color = Color.White, style = MaterialTheme.typography.titleMedium)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
      EqPresets.ALL.forEach { p ->
        FilterChip(selected = selected == p.name, onClick = { selected = p.name; vm.applyEqPreset(p.name); customBands = p.bands }, label = { Text(p.name) })
      }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      Text("Modo Noche:", color = Color.White, modifier = Modifier.padding(top = 12.dp))
      Switch(checked = nightMode, onCheckedChange = { nightMode = it; vm.setNightMode(it); if (it) selected = "Noche" else selected = "Plano" })
      Text(if (nightMode) "Baja graves y volumen al 60%" else "Apagado", color = Color.Gray, modifier = Modifier.padding(top = 12.dp))
    }
    Text("Ajuste manual (5 bandas):", color = Color.White, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
    freqs.forEachIndexed { i, f ->
      Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(f, color = Color.White, modifier = Modifier.width(80.dp))
        Slider(value = customBands[i].toFloat
