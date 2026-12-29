#pragma once
#include <algorithm>
#include <cmath>
#include <cstddef>
namespace afa {
// Allocation-free, stereo-linked peak limiter. A shared detector preserves stereo balance.
class AudioLimiter {
public:
    explicit AudioLimiter(float sampleRate=48000.0f,float ceiling=0.92f,float releaseMs=80.0f)
        : sampleRate_(std::max(8000.0f,sampleRate)),ceiling_(std::clamp(ceiling,0.1f,0.99f)),releaseMs_(std::max(1.0f,releaseMs)){updateReleaseCoefficient();}
    void setSampleRate(float sampleRate){if(!std::isfinite(sampleRate)||sampleRate<8000.0f)return;sampleRate_=sampleRate;updateReleaseCoefficient();reset();}
    void processStereo(float* interleaved,std::size_t frames){
        if(interleaved==nullptr)return;
        for(std::size_t i=0;i<frames;++i){
            float left=interleaved[2*i],right=interleaved[2*i+1];
            if(!std::isfinite(left))left=0.0f;
            if(!std::isfinite(right))right=0.0f;
            const float peak=std::max(std::fabs(left),std::fabs(right));
            envelope_=std::max(peak,envelope_*releaseCoefficient_);
            const float gain=envelope_>ceiling_?ceiling_/envelope_:1.0f;
            interleaved[2*i]=std::clamp(left*gain,-ceiling_,ceiling_);
            interleaved[2*i+1]=std::clamp(right*gain,-ceiling_,ceiling_);
        }
    }
    void reset(){envelope_=0.0f;}
    float ceiling()const{return ceiling_;}
private:
    void updateReleaseCoefficient(){releaseCoefficient_=std::exp(-1.0f/(sampleRate_*releaseMs_*0.001f));}
    float sampleRate_,ceiling_,releaseMs_,releaseCoefficient_{0.0f},envelope_{0.0f};
};
}
