#pragma once
#include <cmath>
#include <cstddef>
namespace afa {
class TestToneGenerator {
public:
 explicit TestToneGenerator(float frequencyHz=20.0f,float amplitude=0.08f):frequencyHz_(frequencyHz),amplitude_(amplitude){}
 void render(float* stereo,std::size_t frames,float sampleRate){
  if(!stereo||sampleRate<=0.0f)return; constexpr float tau=6.28318530717958647692f;
  const float step=tau*frequencyHz_/sampleRate;
  for(std::size_t i=0;i<frames;++i){float s=amplitude_*std::sin(phase_);stereo[2*i]=s;stereo[2*i+1]=s;phase_+=step;if(phase_>=tau)phase_-=tau;}
 }
 void reset(){phase_=0.0f;}
private: float frequencyHz_,amplitude_,phase_{0.0f};
};
}
