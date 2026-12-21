package br.com.rodrigokolb.realguitar.audio

import android.app.Activity
import android.content.Context
import android.content.res.AssetManager
import android.media.AudioManager
import java.lang.ref.WeakReference

class OboeAudioCore(activity: Activity) {
    private val ref = WeakReference(activity)

    fun initialize(appName: String, soundPoolSize: Int = 3, compressVolume: Boolean = true) {
        val activity = ref.get() ?: return
        val am = activity.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val sr = am?.getProperty(AudioManager.PROPERTY_OUTPUT_SAMPLE_RATE)?.toIntOrNull() ?: 48_000
        val buf = am?.getProperty(AudioManager.PROPERTY_OUTPUT_FRAMES_PER_BUFFER)?.toIntOrNull() ?: 256
        initAudioCore(activity.packageResourcePath, appName, sr, buf, soundPoolSize, activity.assets, compressVolume)
    }

    fun releaseAll() = releaseAllSounds()

    private external fun initAudioCore(
        apkPath: String, appName: String, sampleRate: Int, bufferSize: Int,
        soundPoolSize: Int, assetManager: AssetManager, compressVolume: Boolean
    )

    companion object {
        @JvmStatic external fun onForeground()
        @JvmStatic external fun onBackground()
        @JvmStatic external fun pauseTheAudioThread()
        @JvmStatic external fun resumeTheAudioThread()
        @JvmStatic external fun resetTheAudioStream()
        @JvmStatic external fun releaseAllSounds()
        @JvmStatic external fun stopAllSounds()
        @JvmStatic external fun removeAllEffects()
        @JvmStatic external fun setEffectState(effectId: Int, enabled: Boolean)
        @JvmStatic external fun setEffectParams(effectId: Int, value: Float)
        @JvmStatic external fun getOutputPeakLevel(): Float
        @JvmStatic external fun setChannelBend(channel: Int, bendSemitones: Float)
    }
}
