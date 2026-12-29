#pragma once
#include <atomic>
#include <memory>
#include <oboe/Oboe.h>
#include "eq_engine.h"
#include "audio_limiter.h"
#include "audio_test_tone.h"
namespace afa {
class AudioEngine final:public oboe::AudioStreamDataCallback{
public:
 ~AudioEngine()override;bool start();void stop();bool setBandGainDb(int band,float db);bool applyGenrePreset(int presetIndex);bool isRunning()const;
 oboe::DataCallbackResult onAudioReady(oboe::AudioStream*,void*,int32_t)override;
private:
 std::shared_ptr<oboe::AudioStream> stream_;std::unique_ptr<EqEngine> leftEq_,rightEq_;
 AudioLimiter limiter_{48000.0f,0.92f,80.0f};TestToneGenerator tone_{440.0f,.04f};std::atomic<bool> running_{false};
};}
