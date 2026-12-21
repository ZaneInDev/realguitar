#pragma once

#include "AudioRecorder.h"
#include "AudioTypes.h"
#include "EffectsChain.h"

#include <android/asset_manager.h>
#include <oboe/Oboe.h>

#include <array>
#include <atomic>
#include <memory>
#include <mutex>
#include <string>
#include <unordered_map>

namespace rg {

class SoundManager final : public oboe::AudioStreamDataCallback,
                           public oboe::AudioStreamErrorCallback {
public:
    static constexpr size_t kMaxVoices = 64;

    static SoundManager& getInstance();

    void initAudioCore(
        AAssetManager* assetManager,
        int32_t sampleRate,
        int32_t framesPerBurst,
        int32_t soundPoolSize,
        bool compressVolume
    );

    void onForeground();
    void onBackground();
    void pauseAudioThread();
    void resumeAudioThread();
    void resetAudioStream();

    int32_t loadSoundFromAsset(const std::string& path, bool loop, bool usePool);
    int32_t loadSoundFromFileDescriptor(int32_t fd, int32_t length, int32_t offset, bool loop, bool usePool);
    void releaseSound(int32_t soundId);
    void releaseAllSounds();
    void stopAllSounds();

    void playSound(int32_t soundId, int32_t feed, int32_t channel, float channelGain, bool mutePrevious, int32_t legato);
    void playSoundWithParams(int32_t soundId, float rate, float volumeLeft, float volumeRight);
    void pauseSound(int32_t soundId);
    void stopSound(int32_t soundId, float fadeOutSecs);

    void setRateSound(int32_t soundId, float rate);
    void setBendChannel(int32_t channel, float bendSemitones);
    void setVolumeSound(int32_t soundId, float volume);
    void setPanSound(int32_t soundId, float pan);
    void setSfxSound(int32_t soundId, bool isSfx);
    void setMillisecond(int32_t soundId, int32_t type, int32_t value);

    [[nodiscard]] bool isPlayingSound(int32_t soundId) const;
    [[nodiscard]] int32_t getMillisecond(int32_t soundId, int32_t type) const;
    [[nodiscard]] double getCurrentPercent(int32_t soundId) const;
    [[nodiscard]] float getOutputPeakLevel() const noexcept { return outputPeak_.load(std::memory_order_relaxed); }

    void setEffectState(int32_t effectId, bool enabled);
    void setEffectParam(int32_t effectId, float value);
    void removeAllEffects();

    AudioRecorder& recorder() noexcept { return recorder_; }

    oboe::DataCallbackResult onAudioReady(
        oboe::AudioStream* audioStream,
        void* audioData,
        int32_t numFrames
    ) override;

    void onErrorAfterClose(oboe::AudioStream* audioStream, oboe::Result error) override;

private:
    SoundManager() = default;
    ~SoundManager() override;

    bool openStream();
    void closeStream();
    AudioBuffer synthesizeFallbackPluck(int32_t soundId) const;
    int32_t allocateVoiceLocked(int32_t soundId);

    AAssetManager* assetManager_ = nullptr;
    int32_t sampleRate_ = 48000;
    int32_t framesPerBurst_ = 192;
    int32_t soundPoolSize_ = 3;
    bool compressVolume_ = true;

    std::shared_ptr<oboe::AudioStream> stream_;
    EffectsChain effectsChain_{48000};
    AudioRecorder recorder_;

    mutable std::mutex mutex_;
    int32_t nextSoundId_ = 1;
    std::unordered_map<int32_t, std::shared_ptr<AudioBuffer>> buffers_;
    std::array<Voice, kMaxVoices> voices_{};
    std::atomic<bool> paused_{false};
    std::atomic<float> outputPeak_{0.0f};
};

} // namespace rg
