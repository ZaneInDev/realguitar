#pragma once

#include "AudioTypes.h"

#include <array>
#include <atomic>
#include <vector>

namespace rg {

class EffectsChain {
public:
    static constexpr size_t kMaxEffects = static_cast<size_t>(EffectType::Count);

    explicit EffectsChain(int32_t sampleRate = 48000);

    void setSampleRate(int32_t sampleRate);
    void setEffectState(int32_t effectId, bool enabled) noexcept;
    void setEffectParam(int32_t effectId, float value) noexcept;
    void removeAllEffects() noexcept;

    void process(float* interleavedStereo, int32_t numFrames) noexcept;

private:
    float processOverdrive(float x, float drive) const noexcept;
    float processDistortion(float x, float gain) const noexcept;
    float processFuzz(float x, float amount) const noexcept;
    float processCompressor(float x, float amount, float& env) const noexcept;

    int32_t sampleRate_;
    std::array<std::atomic<bool>, kMaxEffects> enabled_{};
    std::array<std::atomic<float>, kMaxEffects> params_{};

    std::vector<float> delayLeft_;
    std::vector<float> delayRight_;
    size_t delayWriteIndex_ = 0;

    std::vector<float> reverbBufL_;
    std::vector<float> reverbBufR_;
    size_t reverbIndex_ = 0;

    float chorusPhase_ = 0.0f;
    float flangerPhase_ = 0.0f;
    float phaserPhase_ = 0.0f;
    float tremoloPhase_ = 0.0f;
    float wahPhase_ = 0.0f;
    float compEnvL_ = 0.0f;
    float compEnvR_ = 0.0f;
    float eqLowL_ = 0.0f;
    float eqLowR_ = 0.0f;
};

} // namespace rg
