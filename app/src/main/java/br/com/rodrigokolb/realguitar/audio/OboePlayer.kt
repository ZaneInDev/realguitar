package br.com.rodrigokolb.realguitar.audio

import android.os.ParcelFileDescriptor
import java.io.File

class OboePlayer {
    var soundId: Int = INVALID_ID
        private set

    fun loadFromAsset(assetPath: String, loop: Boolean = false, usePool: Boolean = true): Boolean {
        if (soundId != INVALID_ID) release()
        soundId = loadSoundFromAsset(assetPath, loop, usePool)
        return soundId != INVALID_ID
    }

    fun loadFromFile(file: File, loop: Boolean = false, usePool: Boolean = true): Boolean {
        if (!file.exists()) return false
        if (soundId != INVALID_ID) release()
        ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
            soundId = loadSoundFromFileDescriptor(pfd.fd, file.length().toInt(), 0, loop, usePool)
        }
        return soundId != INVALID_ID
    }

    fun play(feed: Int = 1, channel: Int = 0, gain: Float = 1f, mutePrevious: Boolean = true, legato: Int = 0) {
        if (soundId != INVALID_ID) playSound(soundId, feed, channel, gain, mutePrevious, legato)
    }

    fun playWithParams(rate: Float, volL: Float = 1f, volR: Float = 1f) {
        if (soundId != INVALID_ID) playSoundWithParams(soundId, rate, volL, volR)
    }

    fun pause() { if (soundId != INVALID_ID) pauseSound(soundId) }
    fun stop(fadeSecs: Float = 0.04f) { if (soundId != INVALID_ID) stopSound(soundId, fadeSecs) }
    fun setRate(rate: Float) { if (soundId != INVALID_ID) setRateSound(soundId, rate) }
    fun setVolume(volume: Float) { if (soundId != INVALID_ID) setVolumeSound(soundId, volume) }
    fun setPan(pan: Float) { if (soundId != INVALID_ID) setPanSound(soundId, pan) }
    fun setSfx(isSfx: Boolean) { if (soundId != INVALID_ID) setSfxSound(soundId, isSfx) }
    fun seekMs(ms: Int) { if (soundId != INVALID_ID) setMillisecond(soundId, 2, ms) }

    fun release() {
        if (soundId != INVALID_ID) {
            releaseSound(soundId)
            soundId = INVALID_ID
        }
    }

    val isPlaying: Boolean get() = soundId != INVALID_ID && isPlayingSound(soundId)
    val durationMs: Int get() = if (soundId != INVALID_ID) getMillisecond(soundId, 3) else 0
    val progress: Double get() = if (soundId != INVALID_ID) getCurrentPercent(soundId) else 0.0

    private external fun loadSoundFromAsset(path: String, loop: Boolean, usePool: Boolean): Int
    private external fun loadSoundFromFileDescriptor(fd: Int, len: Int, off: Int, loop: Boolean, usePool: Boolean): Int
    private external fun releaseSound(id: Int)
    private external fun playSound(id: Int, feed: Int, ch: Int, gain: Float, mutePrev: Boolean, legato: Int)
    private external fun playSoundWithParams(id: Int, rate: Float, vl: Float, vr: Float)
    private external fun pauseSound(id: Int)
    private external fun stopSound(id: Int, fadeOutSecs: Float)
    private external fun setRateSound(id: Int, rate: Float)
    private external fun setVolumeSound(id: Int, volume: Float)
    private external fun setPanSound(id: Int, pan: Float)
    private external fun setSfxSound(id: Int, sfx: Boolean)
    private external fun setMillisecond(id: Int, type: Int, value: Int)
    private external fun getMillisecond(id: Int, type: Int): Int
    private external fun getCurrentPercent(id: Int): Double
    private external fun isPlayingSound(id: Int): Boolean

    companion object { const val INVALID_ID = -1 }
}
