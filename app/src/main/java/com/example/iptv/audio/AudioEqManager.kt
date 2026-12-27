package com.example.iptv.audio
import android.media.audiofx.Equalizer
import android.media.audiofx.BassBoost
import androidx.media3.exoplayer.ExoPlayer

data class EqPreset(val name: String, val bands: List<Short>, val bassBoost: Short = 0)

object EqPresets {
  val FLAT = EqPreset("Plano", listOf(0, 0, 0, 0, 0))
  val BASS = EqPreset("Bass / Fiesta", listOf(800, 500, 0, -200, -400), bassBoost = 800)
  val VOICE = EqPreset("Voz / Podcast", listOf(-400, -200, 400, 800, 400))
  val NIGHT = EqPreset("Noche", listOf(-600, -400, 0, -300, -800))
  val ROCK = EqPreset("Rock", listOf(600, 300, -200, 400, 600))
  val POP = EqPreset("Pop", listOf(200, 400, 500, 300, 100))
  val JAZZ = EqPreset("Jazz", listOf(400, 200, 0, 300, 500))
  val ALL = listOf(FLAT, BASS, VOICE, NIGHT, ROCK, POP, JAZZ)
}

class AudioEqManager(private val audioSessionId: Int) {
  private var eq: Equalizer? = null
  private var bass: BassBoost? = null
  var currentPreset: EqPreset = EqPresets.FLAT
    private set

  fun init() {
    try {
      eq = Equalizer(0, audioSessionId).apply { enabled = true }
      bass = BassBoost(0, audioSessionId).apply { enabled = true }
    } catch (e: Exception) { }
  }

  fun applyPreset(preset: EqPreset) {
    currentPreset = preset
    eq?.let { e ->
      for (i in preset.bands.indices) {
        if (i < e.numberOfBands) e.setBandLevel(i.toShort(), preset.bands[i])
      }
    }
    bass?.setStrength(preset.bassBoost)
  }

  fun setNightMode(on: Boolean, player: ExoPlayer) {
    if (on) { applyPreset(EqPresets.NIGHT); player.volume = 0.6f }
    else { applyPreset(EqPresets.FLAT); player.volume = 1f }
  }

  fun release() {
    try { eq?.release(); bass?.release() } catch (e: Exception) { }
  }
}
