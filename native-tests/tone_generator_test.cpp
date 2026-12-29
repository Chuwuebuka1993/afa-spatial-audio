#include "../app/src/main/cpp/audio_test_tone.h"
#include <algorithm>
#include <cmath>
#include <cstdio>
#include <vector>
int main(){constexpr float rate=48000.0f;constexpr std::size_t n=48000;afa::TestToneGenerator tone(20.0f,0.08f);std::vector<float> x(n*2);tone.render(x.data(),n,rate);float peak=0,prev=x[0];std::size_t crossings=0;for(std::size_t i=0;i<n;++i){float l=x[2*i],r=x[2*i+1];if(!std::isfinite(l)||l!=r)return 1;peak=std::max(peak,std::abs(l));if(prev<=0&&l>0)++crossings;prev=l;}if(std::abs(peak-0.08f)>0.001f||crossings!=20)return 2;std::puts("PASS: 20 Hz stereo tone, 48 kHz, 0.08 peak amplitude");return 0;}
