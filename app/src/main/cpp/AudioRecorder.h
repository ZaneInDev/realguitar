#pragma once

#include <atomic>
#include <cstdint>
#include <fstream>
#include <mutex>
#include <string>

namespace rg {

class AudioRecorder {
public:
    void start(const std::string& tempDir, const std::string& destDir, const std::string& fileName, int32_t sampleRate);
    bool stop();
    void forceStop();
    void writeFrames(const float* interleavedStereo, int32_t numFrames);

    [[nodiscard]] bool isRecording() const noexcept { return recording_.load(std::memory_order_relaxed); }

private:
    void writeWavHeader(std::ofstream& out, uint32_t dataSizeBytes);

    std::atomic<bool> recording_{false};
    std::mutex mutex_;
    std::ofstream output_;
    std::string outputPath_;
    int32_t sampleRate_ = 48000;
    uint32_t bytesWritten_ = 0;
};

} // namespace rg
