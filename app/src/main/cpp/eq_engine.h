#pragma once
#include <array>
#include <atomic>
#include <cstddef>
namespace afa {
class EqEngine {
public:
 explicit EqEngine(float sampleRate); bool setBandGainDb(int band,float gainDb); float bandGainDb(int band) const; void process(float* monoSamples,std::size_t frames); void processStereo(float* interleavedStereo,std::size_t frames,EqEngine& right); void reset(); static constexpr int kBandCount=7;
private:
 struct Biquad{float b0{1},b1{0},b2{0},a1{0},a2{0},z1{0},z2{0};float run(float x);void clear();};
 void updateBand(int band);float sampleRate_;std::array<std::atomic<float>,kBandCount> gains_{};std::array<float,kBandCount> appliedGains_{};std::array<Biquad,kBandCount> filters_{};
};}
