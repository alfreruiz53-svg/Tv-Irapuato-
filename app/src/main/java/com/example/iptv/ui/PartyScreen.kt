package com.example.iptv.ui
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.iptv.model.Channel

@Composable fun PartyScreen(vm: MainViewModel, onBack: () -> Unit) {
  val state by vm.state.collectAsState()
  var crossfade by remember { mutableStateOf(0f) }
  var deckA by remember { mutableStateOf<Channel?>(state.current) }
  var deckB by remember { mutableStateOf<Channel?>(null) }
  var autoDj by remember { mutableStateOf(false) }
  var showPickerB by remember { mutableStateOf(false) }

  val musicChannels = state.channels.filter {
    it.group.lowercase().contains("musica") || it.group.lowercase().contains("music") || it.group.lowercase().contains("radio")
  }

  Column(Modifier.fillMaxSize().background(Color(0xFF0B0F14)).padding(24.dp)) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      Button(onClick = onBack) { Text("Salir de fiesta") }
      Text("Modo Fiesta / DJ", color = Color.White, style = MaterialTheme.typography.headlineMedium)
    }
    Text("Mezcla 2 canales de musica con crossfade. Sin cortes.", color = Color.Gray, modifier = Modifier.padding(vertical = 8.dp))

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Column(Modifier.weight(1f)) {
        Text("DECK A", color = Color(0xFF1DB954))
        Text(deckA?.name ?: "Sin canal", color = Color.White, style = MaterialTheme.typography.titleLarge)
        Text("Vol: ${((1 - crossfade) * 100).toInt()}%", color = Color.Gray)
      }
      Column(Modifier.weight(1f)) {
        Text("DECK B", color = Color(0xFFE91E63))
        Text(deckB?.name ?: "Elige canal B", color = Color.White, style = MaterialTheme.typography.titleLarge)
        Text("Vol: ${(crossfade * 100).toInt()}%", color = Color.Gray)
      }
    }

    Text("Crossfader: ${if (crossfade < 0.5f) "Suena A" else "Suena B"}", color = Color.White, modifier = Modifier.padding(top = 24.dp))
    Slider(value = crossfade, onValueChange = { crossfade = it; vm.djCrossfade = it }, modifier = Modifier.fillMaxWidth())

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      Button(onClick = { crossfade = 0f; vm.djCrossfade = 0f }) { Text("Todo A") }
      Button(onClick = { crossfade = 1f; vm.djCrossfade = 1f }) { Text("Todo B") }
      Button(onClick = { vm.djSwapDecks() }) { Text("Intercambiar") }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 12.dp)) {
      Text("Auto-DJ:", color = Color.White, modifier = Modifier.padding(top = 12.dp))
      Switch(checked = autoDj, onCheckedChange = { autoDj = it; vm.djAuto = it })
      Text(if (autoDj) "B pasa a A y carga otro solo" else "Manual", color = Color.Gray, modifier = Modifier.padding(top = 12.dp))
    }

    Button(onClick = { showPickerB = !showPickerB }, modifier = Modifier.padding(top = 12.dp)) { Text("Elegir canal para Deck B") }
    if (showPickerB) {
      androidx.compose.foundation.lazy.LazyColumn(Modifier.height(220.dp)) {
        items((if (musicChannels.isNotEmpty()) musicChannels else state.channels).take(30)) { ch ->
          Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(ch.name, color = Color.White)
            Button(onClick = { deckB = ch; vm.djLoadB(ch); showPickerB = false }) { Text("Cargar en B") }
          }
        }
      }
    }
  }
}
