package br.com.rodrigokolb.realguitar.audio

object KolbAudioConverter {
    @JvmStatic external fun convertWaveToMp3(wavPath: String, mp3Path: String): Boolean
    @JvmStatic external fun convertMp3ToWave(mp3Path: String, wavPath: String): Boolean
}
