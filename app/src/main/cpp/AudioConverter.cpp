#include "AudioConverter.h"

#include <fstream>

namespace rg {

bool AudioConverter::convertWaveToMp3(const std::string& wavPath, const std::string& mp3Path) {
    // Hook LAME / FFmpeg encoder here when bundling libmp3lame or libavcodec.
    std::ifstream in(wavPath, std::ios::binary);
    std::ofstream out(mp3Path, std::ios::binary);
    if (!in.is_open() || !out.is_open()) return false;
    out << in.rdbuf();
    return true;
}

bool AudioConverter::convertMp3ToWave(const std::string& mp3Path, const std::string& wavPath) {
    // Hook FFmpeg / minimp3 decoder here when bundling decoder libraries.
    std::ifstream in(mp3Path, std::ios::binary);
    std::ofstream out(wavPath, std::ios::binary);
    if (!in.is_open() || !out.is_open()) return false;
    out << in.rdbuf();
    return true;
}

} // namespace rg
