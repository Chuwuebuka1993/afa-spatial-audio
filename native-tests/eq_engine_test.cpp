#include <cassert>
#include <cmath>
#include <iostream>
#include "eq_engine.h"

int main() {
    afa::EqEngine engine(48000.0f);
    float impulse[128] = {};
    impulse[0] = 1.0f;
    engine.process(impulse, 128);
    assert(std::isfinite(impulse[0]));
    for (float sample : impulse) assert(std::isfinite(sample));

    engine.setBandGainDb(0, 0.0f);
    float unity[4] = {0.25f, -0.5f, 0.75f, -1.0f};
    float expected[4] = {0.25f, -0.5f, 0.75f, -1.0f};
    engine.reset();
    engine.process(unity, 4);
    for (int i = 0; i < 4; ++i) assert(std::fabs(unity[i] - expected[i]) < 1e-5f);

    engine.setBandGainDb(0, 99.0f);
    assert(engine.bandGainDb(0) <= 9.0f);
    engine.setBandGainDb(0, -99.0f);
    assert(engine.bandGainDb(0) >= -9.0f);
    assert(!engine.setBandGainDb(99, 3.0f));

    assert(afa::EqEngine::kBandCount == 7);

    constexpr float sampleRate = 48000.0f;
    constexpr float frequency = 20.0f;
    constexpr int totalFrames = 48000 * 4;
    constexpr int measureStart = 48000 * 2;
    float tone[totalFrames];
    for (int i = 0; i < totalFrames; ++i) {
        tone[i] = 0.1f * std::sin(2.0f * 3.14159265358979323846f * frequency * i / sampleRate);
    }
    afa::EqEngine lowFrequencyEngine(sampleRate);
    lowFrequencyEngine.setBandGainDb(0, 6.0f);
    lowFrequencyEngine.process(tone, totalFrames);
    double outputEnergy = 0.0;
    double inputEnergy = 0.0;
    for (int i = measureStart; i < totalFrames; ++i) {
        const double original = 0.1 * std::sin(2.0 * 3.14159265358979323846 * frequency * i / sampleRate);
        outputEnergy += static_cast<double>(tone[i]) * tone[i];
        inputEnergy += original * original;
    }
    const double rmsRatio = std::sqrt(outputEnergy / inputEnergy);
    assert(rmsRatio > 1.8 && rmsRatio < 2.2);

    afa::EqEngine left(sampleRate), right(sampleRate);
    left.setBandGainDb(0, 6.0f);
    float stereo[512] = {};
    for (int i = 0; i < 256; ++i) stereo[2 * i] = 0.1f * std::sin(2.0f * 3.14159265358979323846f * 20.0f * i / sampleRate);
    left.processStereo(stereo, 256, right);
    for (int i = 0; i < 256; ++i) assert(stereo[2 * i + 1] == 0.0f);

    std::cout << "PASS: finite output, unity response, gain bounds, invalid-band rejection, 20 Hz boost, stereo isolation\n";
}
