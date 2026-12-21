cmake_minimum_required(VERSION 3.22.1)
project(audio-core LANGUAGES CXX)

set(CMAKE_CXX_STANDARD 20)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

find_package(oboe REQUIRED CONFIG)
find_library(log-lib log)
find_library(android-lib android)

add_library(audio-core SHARED
    EffectsChain.cpp
    SoundManager.cpp
    AudioRecorder.cpp
    AudioConverter.cpp
    jni_bridge.cpp
)

target_include_directories(audio-core PRIVATE ${CMAKE_CURRENT_SOURCE_DIR})

target_link_libraries(audio-core
    oboe::oboe
    ${log-lib}
    ${android-lib}
)
