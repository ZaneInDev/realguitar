#pragma once

#include <cstdint>
#include <vector>

namespace rg {

enum class EffectType : int32_t {
    Overdrive = 0,
    Distortion = 1,
    Fuzz = 2,
    Reverb = 3,
    Delay = 4,
    Chorus = 5,
    Flanger = 6,
    Phaser = 7,
    Tremolo = 8,
    Compressor = 9,
    Equalizer = 10,
    Wah = 11,
    Count = 12
};

struct AudioBuffer {
    std::vector<float> samples; // Interleaved stereo float32 PCM
    int32_t channels = 2;
    int32_t sampleRate = 48000;

    [[nodiscard]] size_t frameCount() const noexcept {
        return channels > 0 ? samples.size() / static_cast<size_t>(channels) : 0;
    }
};

struct Voice {
    int32_t soundId = -1;
    int32_t channel = 0; // String index 0..5 or SFX channel
    double playhead = 0.0;
    float baseRate = 1.0f;
    float bendMultiplier = 1.0f;
    float volumeLeft = 1.0f;
    float volumeRight = 1.0f;
    float fadeGain = 1.0f;
    float fadeStep = 0.0f;
    int32_t legato = 0;
    bool loop = false;
    bool paused = false;
    bool active = false;
    bool isSfx = false;
};

} // namespace rg
