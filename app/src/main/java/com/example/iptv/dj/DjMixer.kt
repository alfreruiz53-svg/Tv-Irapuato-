package com.example.iptv.dj
import androidx.media3.exoplayer.ExoPlayer
import kotlin.math.cos
import kotlin.math.PI
import kotlin.math.sin

class DjMixer(private val deckA: ExoPlayer, private val deckB: ExoPlayer) {
  var crossfade: Float = 0f
    set(v) { field = v.coerceIn(0f, 1f); applyVolumes() }

  private fun applyVolumes() {
    deckA.volume = cos(crossfade * PI / 2).toFloat()
    deckB.volume = sin(crossfade * PI / 2).toFloat()
  }

  fun loadB(url: String) {
    deckB.setMediaItem(androidx.media3.common.MediaItem.fromUri(url))
    deckB.prepare()
    deckB.play()
  }

  fun stopAll() { deckA.stop(); deckB.stop() }
  fun pauseAll() { deckA.pause(); deckB.pause() }
  fun resumeAll() { deckA.play(); deckB.play() }
}
