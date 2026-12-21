package br.com.rodrigokolb.realguitar.audio

import br.com.rodrigokolb.realguitar.data.model.Chord
import br.com.rodrigokolb.realguitar.data.model.GuitarKit
import br.com.rodrigokolb.realguitar.data.model.GuitarTuning
import br.com.rodrigokolb.realguitar.data.model.PedalEffect
import kotlinx.coroutines.delay

class GuitarAudioEngine {
    private val players = mutableMapOf<String, OboePlayer>()
    private val metronomeHead = OboePlayer()
    private val metronomeNormal = OboePlayer()
    private var currentKit: GuitarKit = GuitarKit.DEFAULT_KITS.first()

    fun initSfx() {
        metronomeHead.loadFromAsset("sfx/metro_head.mp3", loop = false, usePool = true)
        metronomeNormal.loadFromAsset("sfx/metro_normal.mp3", loop = false, usePool = true)
    }

    fun loadKit(kit: GuitarKit) {
        currentKit = kit
        releaseKitSamples()
        GuitarSampleMapper.ANCHORS.forEach { anchor ->
            val path = "${kit.assetFolder}/${anchor.fileName}"
            players[path] = OboePlayer().apply { loadFromAsset(path, loop = false, usePool = true) }
        }
    }

    fun pluckString(stringIndex: Int, fret: Int, tuning: GuitarTuning, gain: Float = 1f) {
        val target = GuitarSampleMapper.resolve(currentKit.assetFolder, tuning.midiNotes, stringIndex, fret)
        val player = players[target.assetPath] ?: OboePlayer().also {
            it.loadFromAsset(target.assetPath, loop = false, usePool = true)
            players[target.assetPath] = it
        }
        val pan = ((stringIndex / 5f) * 2f - 1f) * 0.22f
        player.playWithParams(
            rate = target.playbackRate,
            volL = (gain * (1f - pan)).coerceIn(0f, 1.5f),
            volR = (gain * (1f + pan)).coerceIn(0f, 1.5f)
        )
    }

    fun playMidiNote(midiNote: Int, velocity: Int) {
        val target = GuitarSampleMapper.resolveMidi(currentKit.assetFolder, midiNote)
        val gain = (velocity / 127f).coerceIn(0.05f, 1f)
        players[target.assetPath]?.playWithParams(target.playbackRate, gain, gain)
    }

    suspend fun strumChord(
        chord: Chord,
        tuning: GuitarTuning,
        downstroke: Boolean = true,
        spreadMs: Long = 20L,
        volume: Float = 0.9f
    ) {
        val order = if (downstroke) chord.frets.indices else chord.frets.indices.reversed()
        for (s in order) {
            val fret = chord.frets[s] ?: continue
            pluckString(s, fret, tuning, gain = volume)
            if (spreadMs > 0L) delay(spreadMs)
        }
    }

    fun playMetronomeClick(isAccent: Boolean, volume: Float = 0.8f) {
        val p = if (isAccent) metronomeHead else metronomeNormal
        p.playWithParams(1f, volume, volume)
    }

    fun setBend(stringIndex: Int, semitones: Float) {
        OboeAudioCore.setChannelBend(stringIndex, semitones)
    }

    fun updateEffect(effect: PedalEffect) {
        OboeAudioCore.setEffectState(effect.type.nativeId, effect.enabled)
        OboeAudioCore.setEffectParams(effect.type.nativeId, effect.intensity)
    }

    fun removeAllEffects() = OboeAudioCore.removeAllEffects()
    fun stopAll() = OboeAudioCore.stopAllSounds()
    fun outputPeak(): Float = OboeAudioCore.getOutputPeakLevel()

    fun releaseKitSamples() {
        players.values.forEach { it.release() }
        players.clear()
    }

    fun releaseAll() {
        releaseKitSamples()
        metronomeHead.release()
        metronomeNormal.release()
    }
}
