#include <cassert>
#include <cmath>
#include <iostream>
#include "audio_limiter.h"
int main(){
    constexpr float ceiling=0.92f;
    afa::AudioLimiter limiter(48000.0f,ceiling,80.0f);
    float hotSignal[512];
    for(int i=0;i<256;++i){hotSignal[2*i]=1.8f;hotSignal[2*i+1]=-1.8f;}
    limiter.processStereo(hotSignal,256);
    for(float sample:hotSignal){assert(std::isfinite(sample));assert(std::fabs(sample)<=ceiling+1e-6f);}
    float quietSignal[96000]={};
    for(int i=0;i<48000;++i){quietSignal[2*i]=0.2f;quietSignal[2*i+1]=-0.2f;}
    limiter.processStereo(quietSignal,48000);
    assert(std::fabs(quietSignal[95998]-0.2f)<0.001f);
    assert(std::fabs(quietSignal[95999]+0.2f)<0.001f);
    float stereoBalance[2]={1.5f,0.3f};
    limiter.reset();limiter.processStereo(stereoBalance,1);
    assert(stereoBalance[0]<=ceiling+1e-6f);
    assert(std::fabs(stereoBalance[1]/stereoBalance[0]-0.2f)<1e-6f);
    float invalid[2]={NAN,INFINITY};
    limiter.reset();limiter.processStereo(invalid,1);
    assert(invalid[0]==0.0f&&invalid[1]==0.0f);
    std::cout<<"PASS: limiter bounds peaks, releases toward unity, preserves stereo balance, and silences non-finite samples\n";
}
