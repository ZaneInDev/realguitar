#include "AudioConverter.h"
#include "SoundManager.h"

#include <android/asset_manager_jni.h>
#include <jni.h>

#include <string>

namespace {
std::string jstr(JNIEnv* env, jstring value) {
    if (!value) return {};
    const char* c = env->GetStringUTFChars(value, nullptr);
    std::string out(c ? c : "");
    if (c) env->ReleaseStringUTFChars(value, c);
    return out;
}
} // namespace

extern "C" {

// OboeAudioCore
JNIEXPORT void JNICALL
Java_br_com_rodrigokolb_realguitar_audio_OboeAudioCore_initAudioCore(
    JNIEnv* env, jobject, jstring, jstring, jint sampleRate, jint bufferSize,
    jint soundPoolSize, jobject assetManager, jboolean compressVolume
) {
    AAssetManager* mgr = assetManager ? AAssetManager_fromJava(env, assetManager) : nullptr;
    rg::SoundManager::getInstance().initAudioCore(mgr, sampleRate, bufferSize, soundPoolSize, compressVolume == JNI_TRUE);
}
JNIEXPORT void JNICALL Java_br_com_rodrigokolb_realguitar_audio_OboeAudioCore_onForeground(JNIEnv*, jclass) { rg::SoundManager::getInstance().onForeground(); }
JNIEXPORT void JNICALL Java_br_com_rodrigokolb_realguitar_audio_OboeAudioCore_onBackground(JNIEnv*, jclass) { rg::SoundManager::getInstance().onBackground(); }
JNIEXPORT void JNICALL Java_br_com_rodrigokolb_realguitar_audio_OboeAudioCore_pauseTheAudioThread(JNIEnv*, jclass) { rg::SoundManager::getInstance().pauseAudioThread(); }
JNIEXPORT void JNICALL Java_br_com_rodrigokolb_realguitar_audio_OboeAudioCore_resumeTheAudioThread(JNIEnv*, jclass) { rg::SoundManager::getInstance().resumeAudioThread(); }
JNIEXPORT void JNICALL Java_br_com_rodrigokolb_realguitar_audio_OboeAudioCore_resetTheAudioStream(JNIEnv*, jclass) { rg::SoundManager::getInstance().resetAudioStream(); }
JNIEXPORT void JNICALL Java_br_com_rodrigokolb_realguitar_audio_OboeAudioCore_releaseAllSounds(JNIEnv*, jclass) { rg::SoundManager::getInstance().releaseAllSounds(); }
JNIEXPORT void JNICALL Java_br_com_rodrigokolb_realguitar_audio_OboeAudioCore_stopAllSounds(JNIEnv*, jclass) { rg::SoundManager::getInstance().stopAllSounds(); }
JNIEXPORT void JNICALL Java_br_com_rodrigokolb_realguitar_audio_OboeAudioCore_removeAllEffects(JNIEnv*, jclass) { rg::SoundManager::getInstance().removeAllEffects(); }
JNIEXPORT void JNICALL Java_br_com_rodrigokolb_realguitar_audio_OboeAudioCore_setEffectState(JNIEnv*, jclass, jint id, jboolean on) { rg::SoundManager::getInstance().setEffectState(id, on == JNI_TRUE); }
JNIEXPORT void JNICALL Java_br_com_rodrigokolb_realguitar_audio_OboeAudioCore_setEffectParams(JNIEnv*, jclass, jint id, jfloat v) { rg::SoundManager::getInstance().setEffectParam(id, v); }
JNIEXPORT jfloat JNICALL Java_br_com_rodrigokolb_realguitar_audio_OboeAudioCore_getOutputPeakLevel(JNIEnv*, jclass) { return rg::SoundManager::getInstance().getOutputPeakLevel(); }
JNIEXPORT void JNICALL Java_br_com_rodrigokolb_realguitar_audio_OboeAudioCore_setChannelBend(JNIEnv*, jclass, jint ch, jfloat semi) { rg::SoundManager::getInstance().setBendChannel(ch, semi); }

// OboePlayer
JNIEXPORT jint JNICALL Java_br_com_rodrigokolb_realguitar_audio_OboePlayer_loadSoundFromAsset(JNIEnv* env, jobject, jstring p, jboolean l, jboolean u) {
    return rg::SoundManager::getInstance().loadSoundFromAsset(jstr(env, p), l == JNI_TRUE, u == JNI_TRUE);
}
JNIEXPORT jint JNICALL Java_br_com_rodrigokolb_realguitar_audio_OboePlayer_loadSoundFromFileDescriptor(JNIEnv*, jobject, jint fd, jint len, jint off, jboolean l, jboolean u) {
    return rg::SoundManager::getInstance().loadSoundFromFileDescriptor(fd, len, off, l == JNI_TRUE, u == JNI_TRUE);
}
JNIEXPORT void JNICALL Java_br_com_rodrigokolb_realguitar_audio_OboePlayer_releaseSound(JNIEnv*, jobject, jint id) { rg::SoundManager::getInstance().releaseSound(id); }
JNIEXPORT void JNICALL Java_br_com_rodrigokolb_realguitar_audio_OboePlayer_playSound(JNIEnv*, jobject, jint id, jint f, jint ch, jfloat g, jboolean m, jint leg) {
    rg::SoundManager::getInstance().playSound(id, f, ch, g, m == JNI_TRUE, leg);
}
JNIEXPORT void JNICALL Java_br_com_rodrigokolb_realguitar_audio_OboePlayer_playSoundWithParams(JNIEnv*, jobject, jint id, jfloat r, jfloat vl, jfloat vr) {
    rg::SoundManager::getInstance().playSoundWithParams(id, r, vl, vr);
}
JNIEXPORT void JNICALL Java_br_com_rodrigokolb_realguitar_audio_OboePlayer_pauseSound(JNIEnv*, jobject, jint id) { rg::SoundManager::getInstance().pauseSound(id); }
JNIEXPORT void JNICALL Java_br_com_rodrigokolb_realguitar_audio_OboePlayer_stopSound(JNIEnv*, jobject, jint id, jfloat fade) { rg::SoundManager::getInstance().stopSound(id, fade); }
JNIEXPORT void JNICALL Java_br_com_rodrigokolb_realguitar_audio_OboePlayer_setRateSound(JNIEnv*, jobject, jint id, jfloat r) { rg::SoundManager::getInstance().setRateSound(id, r); }
JNIEXPORT void JNICALL Java_br_com_rodrigokolb_realguitar_audio_OboePlayer_setVolumeSound(JNIEnv*, jobject, jint id, jfloat v) { rg::SoundManager::getInstance().setVolumeSound(id, v); }
JNIEXPORT void JNICALL Java_br_com_rodrigokolb_realguitar_audio_OboePlayer_setPanSound(JNIEnv*, jobject, jint id, jfloat p) { rg::SoundManager::getInstance().setPanSound(id, p); }
JNIEXPORT void JNICALL Java_br_com_rodrigokolb_realguitar_audio_OboePlayer_setSfxSound(JNIEnv*, jobject, jint id, jboolean s) { rg::SoundManager::getInstance().setSfxSound(id, s == JNI_TRUE); }
JNIEXPORT void JNICALL Java_br_com_rodrigokolb_realguitar_audio_OboePlayer_setMillisecond(JNIEnv*, jobject, jint id, jint t, jint v) { rg::SoundManager::getInstance().setMillisecond(id, t, v); }
JNIEXPORT jint JNICALL Java_br_com_rodrigokolb_realguitar_audio_OboePlayer_getMillisecond(JNIEnv*, jobject, jint id, jint t) { return rg::SoundManager::getInstance().getMillisecond(id, t); }
JNIEXPORT jdouble JNICALL Java_br_com_rodrigokolb_realguitar_audio_OboePlayer_getCurrentPercent(JNIEnv*, jobject, jint id) { return rg::SoundManager::getInstance().getCurrentPercent(id); }
JNIEXPORT jboolean JNICALL Java_br_com_rodrigokolb_realguitar_audio_OboePlayer_isPlayingSound(JNIEnv*, jobject, jint id) { return rg::SoundManager::getInstance().isPlayingSound(id) ? JNI_TRUE : JNI_FALSE; }

// OboeRecorder
JNIEXPORT void JNICALL Java_br_com_rodrigokolb_realguitar_audio_OboeRecorder_startRecordingSound(JNIEnv* env, jobject, jstring tmp, jstring dest, jstring name, jboolean) {
    rg::SoundManager::getInstance().recorder().start(jstr(env, tmp), jstr(env, dest), jstr(env, name), 48000);
}
JNIEXPORT jboolean JNICALL Java_br_com_rodrigokolb_realguitar_audio_OboeRecorder_stopRecordingSound(JNIEnv*, jobject) { return rg::SoundManager::getInstance().recorder().stop() ? JNI_TRUE : JNI_FALSE; }
JNIEXPORT jboolean JNICALL Java_br_com_rodrigokolb_realguitar_audio_OboeRecorder_isRecordingSound(JNIEnv*, jobject) { return rg::SoundManager::getInstance().recorder().isRecording() ? JNI_TRUE : JNI_FALSE; }
JNIEXPORT void JNICALL Java_br_com_rodrigokolb_realguitar_audio_OboeRecorder_forceStopRecording(JNIEnv*, jobject) { rg::SoundManager::getInstance().recorder().forceStop(); }

// KolbAudioConverter
JNIEXPORT jboolean JNICALL Java_br_com_rodrigokolb_realguitar_audio_KolbAudioConverter_convertWaveToMp3(JNIEnv* env, jclass, jstring w, jstring m) {
    return rg::AudioConverter::convertWaveToMp3(jstr(env, w), jstr(env, m)) ? JNI_TRUE : JNI_FALSE;
}
JNIEXPORT jboolean JNICALL Java_br_com_rodrigokolb_realguitar_audio_KolbAudioConverter_convertMp3ToWave(JNIEnv* env, jclass, jstring m, jstring w) {
    return rg::AudioConverter::convertMp3ToWave(jstr(env, m), jstr(env, w)) ? JNI_TRUE : JNI_FALSE;
}

} // extern "C"
