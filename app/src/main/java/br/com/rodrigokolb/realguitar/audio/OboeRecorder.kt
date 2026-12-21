package br.com.rodrigokolb.realguitar.audio

import android.content.Context
import java.io.File

class OboeRecorder {
    private var outputPath: String? = null

    fun start(context: Context, destDir: File, fileName: String): String {
        val safeTmp = context.cacheDir.absolutePath.replace(' ', '_') + File.separator
        val safeDest = destDir.absolutePath.replace(' ', '_') + File.separator
        val safeName = fileName.replace(' ', '_')
        startRecordingSound(safeTmp, safeDest, safeName, false)
        return "$safeDest$safeName.wav".also { outputPath = it }
    }

    fun stop(): String? {
        if (isRecordingSound()) stopRecordingSound()
        return outputPath
    }

    fun forceStop() {
        if (isRecordingSound()) forceStopRecording()
    }

    val isRecording: Boolean get() = isRecordingSound()

    private external fun startRecordingSound(tmpDir: String, destDir: String, fileName: String, silenced: Boolean)
    private external fun stopRecordingSound(): Boolean
    private external fun isRecordingSound(): Boolean
    private external fun forceStopRecording()
}
