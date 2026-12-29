#include "../app/src/main/cpp/audio_test_tone.h"
#include <algorithm>
#include <cmath>
#include <cstdio>
#include <vector>
int main(){
 constexpr float rate=48000.0f;
 constexpr std::size_t n=48000;
 afa::TestToneGenerator tone(440.0f,0.04f);
 std::vector<float> x(n*2);
 tone.render(x.data(),n,rate);
 float peak=0,prev=x[0];
 std::size_t crossings=0;
 for(std::size_t i=0;i<n;++i){
  float l=x[2*i],r=x[2*i+1];
  if(!std::isfinite(l)||l!=r)return 1;
  peak=std::max(peak,std::abs(l));
  if(prev<=0&&l>0)++crossings;
  prev=l;
 }
 if(std::abs(peak-0.04f)>0.001f||crossings!=440)return 2;
 std::puts("PASS: audible-range 440 Hz stereo calibration tone, 48 kHz, 0.04 peak amplitude");
 return 0;
}
