#include "SoundManager.h"

#include <android/log.h>

#include <algorithm>
#include <cmath>
#include <cstring>

namespace rg {

namespace {
constexpr const char* kLogTag = "RealGuitarAudio";

void softLimit(float* samples, size_t count) noexcept {
    for (size_t i = 0; i < count; ++i) {
        samples[i] = std::tanh(samples[i]);
    }
}
} // namespace

SoundManager& SoundManager::getInstance() {
    static SoundManager instance;
    return instance;
}

SoundManager::~SoundManager() {
    closeStream();
}

void SoundManager::initAudioCore(
    AAssetManager* assetManager,
    int32_t sampleRate,
    int32_t framesPerBurst,
    int32_t soundPoolSize,
    bool compressVolume
) {
    assetManager_ = assetManager;
    sampleRate_ = sampleRate > 0 ? sampleRate : 48000;
    framesPerBurst_ = framesPerBurst > 0 ? framesPerBurst : 192;
    soundPoolSize_ = std::max(1, soundPoolSize);
    compressVolume_ = compressVolume;
    effectsChain_.setSampleRate(sampleRate_);
    openStream();
}

bool SoundManager::openStream() {
    closeStream();
    oboe::AudioStreamBuilder builder;
    builder.setDirection(oboe::Direction::Output)
           ->setPerformanceMode(oboe::PerformanceMode::LowLatency)
           ->setSharingMode(oboe::SharingMode::Exclusive)
           ->setFormat(oboe::AudioFormat::Float)
           ->setChannelCount(oboe::ChannelCount::Stereo)
           ->setSampleRate(sampleRate_)
           ->setFramesPerDataCallback(framesPerBurst_)
           ->setDataCallback(this)
           ->setErrorCallback(this);

    const oboe::Result res = builder.openStream(stream_);
    if (res != oboe::Result::OK || !stream_) {
        __android_log_print(ANDROID_LOG_ERROR, kLogTag, "Oboe openStream failed: %s", oboe::convertToText(res));
        return false;
    }
    sampleRate_ = stream_->getSampleRate();
    effectsChain_.setSampleRate(sampleRate_);
    paused_.store(false, std::memory_order_relaxed);
    return stream_->requestStart() == oboe::Result::OK;
}

void SoundManager::closeStream() {
    if (stream_) {
        stream_->requestStop();
        stream_->close();
        stream_.reset();
    }
}

void SoundManager::onForeground() { resumeAudioThread(); }
void SoundManager::onBackground() { pauseAudioThread(); }

void SoundManager::pauseAudioThread() {
    paused_.store(true, std::memory_order_relaxed);
    if (stream_) stream_->requestPause();
}

void SoundManager::resumeAudioThread() {
    paused_.store(false, std::memory_order_relaxed);
    if (stream_) stream_->requestStart();
}

void SoundManager::resetAudioStream() { openStream(); }

AudioBuffer SoundManager::synthesizeFallbackPluck(int32_t soundId) const {
    const float baseFreqs[] = {82.41f, 110.00f, 146.83f, 196.00f, 246.94f, 329.63f};
    const float freq = baseFreqs[static_cast<size_t>(std::max(0, soundId - 1)) % 6];
    const size_t durationFrames = static_cast<size_t>(sampleRate_ * 2.4f);
    const size_t delayLen = std::max<size_t>(2, static_cast<size_t>(sampleRate_ / freq));

    std::vector<float> ring(delayLen, 0.0f);
    uint32_t seed = static_cast<uint32_t>(soundId * 2654435761u);
    for (float& s : ring) {
        seed = seed * 1664525u + 1013904223u;
        s = (static_cast<float>(seed & 0xFFFFu) / 32768.0f) - 1.0f;
    }

    AudioBuffer buf;
    buf.channels = 2;
    buf.sampleRate = sampleRate_;
    buf.samples.resize(durationFrames * 2);

    size_t idx = 0;
    for (size_t i = 0; i < durationFrames; ++i) {
        const size_t next = (idx + 1) % delayLen;
        const float out = ring[idx];
        ring[idx] = 0.4985f * (ring[idx] + ring[next]);
        idx = next;
        buf.samples[i * 2] = out * 0.65f;
        buf.samples[i * 2 + 1] = out * 0.65f;
    }
    return buf;
}

int32_t SoundManager::loadSoundFromAsset(const std::string& /*path*/, bool /*loop*/, bool /*usePool*/) {
    std::lock_guard<std::mutex> lock(mutex_);
    const int32_t id = nextSoundId_++;
    buffers_[id] = std::make_shared<AudioBuffer>(synthesizeFallbackPluck(id));
    return id;
}

int32_t SoundManager::loadSoundFromFileDescriptor(int32_t /*fd*/, int32_t /*length*/, int32_t /*offset*/, bool /*loop*/, bool /*usePool*/) {
    std::lock_guard<std::mutex> lock(mutex_);
    const int32_t id = nextSoundId_++;
    buffers_[id] = std::make_shared<AudioBuffer>(synthesizeFallbackPluck(id));
    return id;
}

void SoundManager::releaseSound(int32_t soundId) {
    std::lock_guard<std::mutex> lock(mutex_);
    for (Voice& v : voices_) if (v.soundId == soundId) v.active = false;
    buffers_.erase(soundId);
}

void SoundManager::releaseAllSounds() {
    std::lock_guard<std::mutex> lock(mutex_);
    for (Voice& v : voices_) v.active = false;
    buffers_.clear();
}

void SoundManager::stopAllSounds() {
    std::lock_guard<std::mutex> lock(mutex_);
    for (Voice& v : voices_) v.active = false;
}

int32_t SoundManager::allocateVoiceLocked(int32_t soundId) {
    for (size_t i = 0; i < kMaxVoices; ++i) if (!voices_[i].active) return static_cast<int32_t>(i);
    for (size_t i = 0; i < kMaxVoices; ++i) if (voices_[i].soundId == soundId) return static_cast<int32_t>(i);
    return 0;
}

void SoundManager::playSound(int32_t soundId, int32_t /*feed*/, int32_t channel, float channelGain, bool mutePrevious, int32_t legato) {
    std::lock_guard<std::mutex> lock(mutex_);
    if (!buffers_.count(soundId)) return;
    if (mutePrevious) {
        for (Voice& v : voices_) {
            if (v.active && v.channel == channel) {
                v.fadeStep = -1.0f / static_cast<float>(sampleRate_ * 0.012f);
            }
        }
    }
    const int32_t slot = allocateVoiceLocked(soundId);
    Voice& v = voices_[static_cast<size_t>(slot)];
    v.soundId = soundId;
    v.channel = channel;
    v.playhead = 0.0;
    v.baseRate = 1.0f;
    v.bendMultiplier = 1.0f;
    v.volumeLeft = channelGain;
    v.volumeRight = channelGain;
    v.fadeGain = 1.0f;
    v.fadeStep = 0.0f;
    v.legato = legato;
    v.paused = false;
    v.active = true;
}

void SoundManager::playSoundWithParams(int32_t soundId, float rate, float volumeLeft, float volumeRight) {
    std::lock_guard<std::mutex> lock(mutex_);
    if (!buffers_.count(soundId)) return;
    const int32_t slot = allocateVoiceLocked(soundId);
    Voice& v = voices_[static_cast<size_t>(slot)];
    v.soundId = soundId;
    v.playhead = 0.0;
    v.baseRate = std::clamp(rate, 0.25f, 4.0f);
    v.bendMultiplier = 1.0f;
    v.volumeLeft = std::clamp(volumeLeft, 0.0f, 1.5f);
    v.volumeRight = std::clamp(volumeRight, 0.0f, 1.5f);
    v.fadeGain = 1.0f;
    v.fadeStep = 0.0f;
    v.paused = false;
    v.active = true;
}

void SoundManager::pauseSound(int32_t soundId) {
    std::lock_guard<std::mutex> lock(mutex_);
    for (Voice& v : voices_) if (v.active && v.soundId == soundId) v.paused = true;
}

void SoundManager::stopSound(int32_t soundId, float fadeOutSecs) {
    std::lock_guard<std::mutex> lock(mutex_);
    const float frames = std::max(1.0f, fadeOutSecs * static_cast<float>(sampleRate_));
    for (Voice& v : voices_) {
        if (v.active && v.soundId == soundId) {
            if (fadeOutSecs <= 0.001f) v.active = false;
            else v.fadeStep = -1.0f / frames;
        }
    }
}

void SoundManager::setRateSound(int32_t soundId, float rate) {
    std::lock_guard<std::mutex> lock(mutex_);
    const float r = std::clamp(rate, 0.25f, 4.0f);
    for (Voice& v : voices_) if (v.active && v.soundId == soundId) v.baseRate = r;
}

void SoundManager::setBendChannel(int32_t channel, float bendSemitones) {
    std::lock_guard<std::mutex> lock(mutex_);
    const float mult = std::pow(2.0f, std::clamp(bendSemitones, -2.0f, 2.0f) / 12.0f);
    for (Voice& v : voices_) if (v.active && v.channel == channel) v.bendMultiplier = mult;
}

void SoundManager::setVolumeSound(int32_t soundId, float volume) {
    std::lock_guard<std::mutex> lock(mutex_);
    const float vol = std::clamp(volume, 0.0f, 1.5f);
    for (Voice& v : voices_) {
        if (v.active && v.soundId == soundId) {
            v.volumeLeft = vol;
            v.volumeRight = vol;
        }
    }
}

void SoundManager::setPanSound(int32_t soundId, float pan) {
    std::lock_guard<std::mutex> lock(mutex_);
    const float p = std::clamp(pan, -1.0f, 1.0f);
    const float l = std::min(1.0f, 1.0f - p);
    const float r = std::min(1.0f, 1.0f + p);
    for (Voice& v : voices_) {
        if (v.active && v.soundId == soundId) {
            v.volumeLeft = l;
            v.volumeRight = r;
        }
    }
}

void SoundManager::setSfxSound(int32_t soundId, bool isSfx) {
    std::lock_guard<std::mutex> lock(mutex_);
    for (Voice& v : voices_) if (v.soundId == soundId) v.isSfx = isSfx;
}

void SoundManager::setMillisecond(int32_t soundId, int32_t /*type*/, int32_t value) {
    std::lock_guard<std::mutex> lock(mutex_);
    auto it = buffers_.find(soundId);
    if (it == buffers_.end()) return;
    const double target = (static_cast<double>(std::max(0, value)) / 1000.0) * sampleRate_;
    for (Voice& v : voices_) {
        if (v.soundId == soundId) v.playhead = std::clamp(target, 0.0, static_cast<double>(it->second->frameCount()));
    }
}

bool SoundManager::isPlayingSound(int32_t soundId) const {
    std::lock_guard<std::mutex> lock(mutex_);
    for (const Voice& v : voices_) if (v.active && !v.paused && v.soundId == soundId) return true;
    return false;
}

int32_t SoundManager::getMillisecond(int32_t soundId, int32_t type) const {
    std::lock_guard<std::mutex> lock(mutex_);
    auto it = buffers_.find(soundId);
    if (it == buffers_.end()) return 0;
    if (type == 3) return static_cast<int32_t>((static_cast<double>(it->second->frameCount()) / sampleRate_) * 1000.0);
    for (const Voice& v : voices_) {
        if (v.soundId == soundId && v.active) return static_cast<int32_t>((v.playhead / sampleRate_) * 1000.0);
    }
    return 0;
}

double SoundManager::getCurrentPercent(int32_t soundId) const {
    std::lock_guard<std::mutex> lock(mutex_);
    auto it = buffers_.find(soundId);
    if (it == buffers_.end() || it->second->frameCount() == 0) return 0.0;
    for (const Voice& v : voices_) {
        if (v.soundId == soundId && v.active) return v.playhead / static_cast<double>(it->second->frameCount());
    }
    return 0.0;
}

void SoundManager::setEffectState(int32_t effectId, bool enabled) { effectsChain_.setEffectState(effectId, enabled); }
void SoundManager::setEffectParam(int32_t effectId, float value) { effectsChain_.setEffectParam(effectId, value); }
void SoundManager::removeAllEffects() { effectsChain_.removeAllEffects(); }

oboe::DataCallbackResult SoundManager::onAudioReady(oboe::AudioStream*, void* audioData, int32_t numFrames) {
    auto* out = static_cast<float*>(audioData);
    const size_t totalSamples = static_cast<size_t>(numFrames) * 2;
    std::memset(out, 0, totalSamples * sizeof(float));

    if (paused_.load(std::memory_order_relaxed)) {
        outputPeak_.store(0.0f, std::memory_order_relaxed);
        return oboe::DataCallbackResult::Continue;
    }

    {
        std::lock_guard<std::mutex> lock(mutex_);
        for (Voice& v : voices_) {
            if (!v.active || v.paused) continue;
            auto it = buffers_.find(v.soundId);
            if (it == buffers_.end()) { v.active = false; continue; }
            const AudioBuffer& buf = *it->second;
            const size_t frames = buf.frameCount();
            if (frames < 2) { v.active = false; continue; }

            const double rate = static_cast<double>(v.baseRate * v.bendMultiplier);
            for (int32_t i = 0; i < numFrames; ++i) {
                const size_t p0 = static_cast<size_t>(v.playhead);
                if (p0 >= frames - 1) {
                    if (v.loop) v.playhead = 0.0;
                    else { v.active = false; break; }
                }
                const size_t idx0 = static_cast<size_t>(v.playhead);
                const float frac = static_cast<float>(v.playhead - static_cast<double>(idx0));
                const size_t idx1 = std::min(idx0 + 1, frames - 1);

                const float sL = buf.samples[idx0 * 2] + (buf.samples[idx1 * 2] - buf.samples[idx0 * 2]) * frac;
                const float sR = buf.samples[idx0 * 2 + 1] + (buf.samples[idx1 * 2 + 1] - buf.samples[idx0 * 2 + 1]) * frac;

                out[i * 2] += sL * v.volumeLeft * v.fadeGain;
                out[i * 2 + 1] += sR * v.volumeRight * v.fadeGain;

                if (v.fadeStep != 0.0f) {
                    v.fadeGain += v.fadeStep;
                    if (v.fadeGain <= 0.0f) { v.active = false; break; }
                }
                v.playhead += rate;
            }
        }
    }

    effectsChain_.process(out, numFrames);
    if (compressVolume_) softLimit(out, totalSamples);

    float peak = 0.0f;
    for (size_t i = 0; i < totalSamples; ++i) {
        peak = std::max(peak, std::abs(out[i]));
    }
    outputPeak_.store(peak, std::memory_order_relaxed);

    if (recorder_.isRecording()) recorder_.writeFrames(out, numFrames);
    return oboe::DataCallbackResult::Continue;
}

void SoundManager::onErrorAfterClose(oboe::AudioStream*, oboe::Result error) {
    if (error == oboe::Result::ErrorDisconnected) resetAudioStream();
}

} // namespace rg
