#pragma once

#include <string>

namespace rg {

class AudioConverter {
public:
    static bool convertWaveToMp3(const std::string& wavPath, const std::string& mp3Path);
    static bool convertMp3ToWave(const std::string& mp3Path, const std::string& wavPath);
};

} // namespace rg
