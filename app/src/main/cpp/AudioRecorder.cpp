#include "AudioRecorder.h"

#include <algorithm>

namespace rg {

void AudioRecorder::start(const std::string&, const std::string& destDir, const std::string& fileName, int32_t sampleRate) {
    std::lock_guard<std::mutex> lock(mutex_);
    if (recording_.load(std::memory_order_relaxed)) return;
    sampleRate_ = sampleRate > 0 ? sampleRate : 48000;
    outputPath_ = destDir + fileName + ".wav";
    bytesWritten_ = 0;
    output_.open(outputPath_, std::ios::binary | std::ios::trunc);
    if (!output_.is_open()) return;
    writeWavHeader(output_, 0);
    recording_.store(true, std::memory_order_relaxed);
}

bool AudioRecorder::stop() {
    std::lock_guard<std::mutex> lock(mutex_);
    if (!recording_.load(std::memory_order_relaxed)) return false;
    recording_.store(false, std::memory_order_relaxed);
    if (output_.is_open()) {
        output_.seekp(0, std::ios::beg);
        writeWavHeader(output_, bytesWritten_);
        output_.close();
    }
    return true;
}

void AudioRecorder::forceStop() { stop(); }

void AudioRecorder::writeFrames(const float* interleavedStereo, int32_t numFrames) {
    std::lock_guard<std::mutex> lock(mutex_);
    if (!output_.is_open()) return;
    const int32_t total = numFrames * 2;
    for (int32_t i = 0; i < total; ++i) {
        const auto pcm16 = static_cast<int16_t>(std::clamp(interleavedStereo[i], -1.0f, 1.0f) * 32767.0f);
        output_.write(reinterpret_cast<const char*>(&pcm16), sizeof(int16_t));
        bytesWritten_ += sizeof(int16_t);
    }
}

void AudioRecorder::writeWavHeader(std::ofstream& out, uint32_t dataSizeBytes) {
    const uint16_t channels = 2;
    const uint16_t bitsPerSample = 16;
    const uint32_t byteRate = static_cast<uint32_t>(sampleRate_) * channels * (bitsPerSample / 8);
    const uint16_t blockAlign = channels * (bitsPerSample / 8);
    const uint32_t riffSize = 36 + dataSizeBytes;
    const uint32_t fmtSize = 16;
    const uint16_t audioFormat = 1;
    const auto sr = static_cast<uint32_t>(sampleRate_);

    out.write("RIFF", 4);
    out.write(reinterpret_cast<const char*>(&riffSize), 4);
    out.write("WAVE", 4);
    out.write("fmt ", 4);
    out.write(reinterpret_cast<const char*>(&fmtSize), 4);
    out.write(reinterpret_cast<const char*>(&audioFormat), 2);
    out.write(reinterpret_cast<const char*>(&channels), 2);
    out.write(reinterpret_cast<const char*>(&sr), 4);
    out.write(reinterpret_cast<const char*>(&byteRate), 4);
    out.write(reinterpret_cast<const char*>(&blockAlign), 2);
    out.write(reinterpret_cast<const char*>(&bitsPerSample), 2);
    out.write("data", 4);
    out.write(reinterpret_cast<const char*>(&dataSizeBytes), 4);
}

} // namespace rg
