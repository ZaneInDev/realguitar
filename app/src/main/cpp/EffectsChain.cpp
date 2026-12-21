#include "EffectsChain.h"

#include <algorithm>
#include <cmath>

namespace rg {

namespace {
constexpr float kTwoPi = 6.28318530717958647692f;
} // namespace

EffectsChain::EffectsChain(int32_t sampleRate)
    : sampleRate_(sampleRate > 0 ? sampleRate : 48000) {
    removeAllEffects();
    setSampleRate(sampleRate_);
}

void EffectsChain::setSampleRate(int32_t sampleRate) {
    sampleRate_ = sampleRate > 0 ? sampleRate : 48000;
    const size_t maxDelay = static_cast<size_t>(sampleRate_ * 1.5f);
    delayLeft_.assign(maxDelay, 0.0f);
    delayRight_.assign(maxDelay, 0.0f);
    delayWriteIndex_ = 0;

    const size_t reverbLen = std::max<size_t>(64, static_cast<size_t>(sampleRate_ * 0.089f));
    reverbBufL_.assign(reverbLen, 0.0f);
    reverbBufR_.assign(reverbLen + 173, 0.0f);
    reverbIndex_ = 0;
}

void EffectsChain::setEffectState(int32_t effectId, bool enabled) noexcept {
    if (effectId >= 0 && static_cast<size_t>(effectId) < kMaxEffects) {
        enabled_[static_cast<size_t>(effectId)].store(enabled, std::memory_order_relaxed);
    }
}

void EffectsChain::setEffectParam(int32_t effectId, float value) noexcept {
    if (effectId >= 0 && static_cast<size_t>(effectId) < kMaxEffects) {
        params_[static_cast<size_t>(effectId)].store(std::clamp(value, 0.0f, 1.0f), std::memory_order_relaxed);
    }
}

void EffectsChain::removeAllEffects() noexcept {
    for (size_t i = 0; i < kMaxEffects; ++i) {
        enabled_[i].store(false, std::memory_order_relaxed);
        params_[i].store(0.5f, std::memory_order_relaxed);
    }
}

float EffectsChain::processOverdrive(float x, float drive) const noexcept {
    const float k = 1.0f + drive * 8.0f;
    return std::tanh(x * k) / std::tanh(k);
}

float EffectsChain::processDistortion(float x, float gain) const noexcept {
    const float k = 2.0f + gain * 28.0f;
    return std::clamp(x * k, -1.0f, 1.0f) * 0.68f;
}

float EffectsChain::processFuzz(float x, float amount) const noexcept {
    const float k = 4.0f + amount * 40.0f;
    const float clipped = std::clamp(x * k, -1.0f, 1.0f);
    return (clipped >= 0.0f ? 1.0f - std::exp(-clipped * 3.0f) : -1.0f + std::exp(clipped * 3.0f)) * 0.65f;
}

float EffectsChain::processCompressor(float x, float amount, float& env) const noexcept {
    const float absX = std::abs(x);
    env = absX > env ? env * 0.9f + absX * 0.1f : env * 0.9992f + absX * 0.0008f;
    const float threshold = 0.65f - amount * 0.45f;
    if (env > threshold) {
        const float ratio = 1.0f + amount * 5.0f;
        const float gain = (threshold + (env - threshold) / ratio) / (env + 1e-6f);
        return x * gain * (1.0f + amount * 0.5f);
    }
    return x * (1.0f + amount * 0.35f);
}

void EffectsChain::process(float* interleavedStereo, int32_t numFrames) noexcept {
    auto isOn = [this](EffectType t) {
        return enabled_[static_cast<size_t>(t)].load(std::memory_order_relaxed);
    };
    auto param = [this](EffectType t) {
        return params_[static_cast<size_t>(t)].load(std::memory_order_relaxed);
    };

    const bool overdriveOn = isOn(EffectType::Overdrive);
    const bool distortionOn = isOn(EffectType::Distortion);
    const bool fuzzOn = isOn(EffectType::Fuzz);
    const bool reverbOn = isOn(EffectType::Reverb);
    const bool delayOn = isOn(EffectType::Delay);
    const bool chorusOn = isOn(EffectType::Chorus);
    const bool flangerOn = isOn(EffectType::Flanger);
    const bool phaserOn = isOn(EffectType::Phaser);
    const bool tremoloOn = isOn(EffectType::Tremolo);
    const bool compOn = isOn(EffectType::Compressor);
    const bool eqOn = isOn(EffectType::Equalizer);
    const bool wahOn = isOn(EffectType::Wah);

    const float sr = static_cast<float>(sampleRate_);
    const float odAmt = param(EffectType::Overdrive);
    const float distAmt = param(EffectType::Distortion);
    const float fuzzAmt = param(EffectType::Fuzz);
    const float revAmt = param(EffectType::Reverb);
    const float delAmt = param(EffectType::Delay);
    const float choAmt = param(EffectType::Chorus);
    const float flaAmt = param(EffectType::Flanger);
    const float phaAmt = param(EffectType::Phaser);
    const float treAmt = param(EffectType::Tremolo);
    const float comAmt = param(EffectType::Compressor);
    const float eqAmt = param(EffectType::Equalizer);
    const float wahAmt = param(EffectType::Wah);

    const size_t delayLen = delayLeft_.size();
    const size_t delayOffset = std::clamp<size_t>(static_cast<size_t>(sr * (0.12f + delAmt * 0.48f)), 1, delayLen - 1);

    for (int32_t i = 0; i < numFrames; ++i) {
        float l = interleavedStereo[i * 2];
        float r = interleavedStereo[i * 2 + 1];

        if (compOn) {
            l = processCompressor(l, comAmt, compEnvL_);
            r = processCompressor(r, comAmt, compEnvR_);
        }
        if (wahOn) {
            const float sweep = 0.25f + 0.7f * (0.5f + 0.5f * std::sin(wahPhase_));
            eqLowL_ += sweep * (l - eqLowL_);
            eqLowR_ += sweep * (r - eqLowR_);
            l = l * (1.0f - wahAmt * 0.7f) + eqLowL_ * (wahAmt * 0.9f);
            r = r * (1.0f - wahAmt * 0.7f) + eqLowR_ * (wahAmt * 0.9f);
            wahPhase_ += kTwoPi * (0.9f + wahAmt * 3.0f) / sr;
            if (wahPhase_ >= kTwoPi) wahPhase_ -= kTwoPi;
        }
        if (overdriveOn) {
            l = processOverdrive(l, odAmt);
            r = processOverdrive(r, odAmt);
        }
        if (distortionOn) {
            l = processDistortion(l, distAmt);
            r = processDistortion(r, distAmt);
        }
        if (fuzzOn) {
            l = processFuzz(l, fuzzAmt);
            r = processFuzz(r, fuzzAmt);
        }
        if (eqOn) {
            eqLowL_ += 0.08f * (l - eqLowL_);
            eqLowR_ += 0.08f * (r - eqLowR_);
            const float bassBoost = (eqAmt - 0.5f) * 1.4f;
            l += eqLowL_ * bassBoost;
            r += eqLowR_ * bassBoost;
        }
        if (chorusOn && delayLen > 512) {
            const float mod = (std::sin(chorusPhase_) * 0.5f + 0.5f) * 0.015f * sr;
            const size_t readPos = (delayWriteIndex_ + delayLen - static_cast<size_t>(mod + 32)) % delayLen;
            l = l * (1.0f - choAmt * 0.35f) + delayLeft_[readPos] * (choAmt * 0.35f);
            r = r * (1.0f - choAmt * 0.35f) + delayRight_[readPos] * (choAmt * 0.35f);
            chorusPhase_ += kTwoPi * (0.6f + choAmt * 2.2f) / sr;
            if (chorusPhase_ >= kTwoPi) chorusPhase_ -= kTwoPi;
        }
        if (flangerOn && delayLen > 256) {
            const float mod = (std::sin(flangerPhase_) * 0.5f + 0.5f) * 0.005f * sr;
            const size_t readPos = (delayWriteIndex_ + delayLen - static_cast<size_t>(mod + 8)) % delayLen;
            l = l * 0.7f + delayLeft_[readPos] * (flaAmt * 0.55f);
            r = r * 0.7f + delayRight_[readPos] * (flaAmt * 0.55f);
            flangerPhase_ += kTwoPi * (0.25f + flaAmt * 1.5f) / sr;
            if (flangerPhase_ >= kTwoPi) flangerPhase_ -= kTwoPi;
        }
        if (phaserOn) {
            const float depth = 0.5f + 0.45f * std::sin(phaserPhase_);
            l = l * (1.0f - phaAmt * 0.4f) + l * depth * (phaAmt * 0.4f);
            r = r * (1.0f - phaAmt * 0.4f) + r * depth * (phaAmt * 0.4f);
            phaserPhase_ += kTwoPi * (0.3f + phaAmt * 2.0f) / sr;
            if (phaserPhase_ >= kTwoPi) phaserPhase_ -= kTwoPi;
        }
        if (delayOn && delayLen > 1) {
            const size_t readPos = (delayWriteIndex_ + delayLen - delayOffset) % delayLen;
            const float dl = delayLeft_[readPos];
            const float dr = delayRight_[readPos];
            const float fb = 0.25f + delAmt * 0.42f;
            delayLeft_[delayWriteIndex_] = std::clamp(l + dl * fb, -1.0f, 1.0f);
            delayRight_[delayWriteIndex_] = std::clamp(r + dr * fb, -1.0f, 1.0f);
            l += dl * (delAmt * 0.5f);
            r += dr * (delAmt * 0.5f);
        } else if (delayLen > 1) {
            delayLeft_[delayWriteIndex_] = l;
            delayRight_[delayWriteIndex_] = r;
        }
        delayWriteIndex_ = (delayWriteIndex_ + 1) % delayLen;

        if (reverbOn && !reverbBufL_.empty()) {
            const size_t idxL = reverbIndex_ % reverbBufL_.size();
            const size_t idxR = reverbIndex_ % reverbBufR_.size();
            const float rl = reverbBufL_[idxL];
            const float rr = reverbBufR_[idxR];
            const float decay = 0.4f + revAmt * 0.44f;
            reverbBufL_[idxL] = l + rl * decay;
            reverbBufR_[idxR] = r + rr * decay;
            l = l * (1.0f - revAmt * 0.4f) + rl * (revAmt * 0.4f);
            r = r * (1.0f - revAmt * 0.4f) + rr * (revAmt * 0.4f);
            ++reverbIndex_;
        }
        if (tremoloOn) {
            const float gain = 1.0f - treAmt * (0.5f + 0.5f * std::sin(tremoloPhase_));
            l *= gain;
            r *= gain;
            tremoloPhase_ += kTwoPi * (2.0f + treAmt * 8.0f) / sr;
            if (tremoloPhase_ >= kTwoPi) tremoloPhase_ -= kTwoPi;
        }

        interleavedStereo[i * 2] = std::clamp(l, -1.0f, 1.0f);
        interleavedStereo[i * 2 + 1] = std::clamp(r, -1.0f, 1.0f);
    }
}

} // namespace rg
