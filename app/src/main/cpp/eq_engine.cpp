#include "eq_engine.h"
#include <algorithm>
#include <cmath>
namespace afa { namespace {constexpr float pi=3.14159265358979323846f;constexpr float frequencies[EqEngine::kBandCount]={20,40,120,350,1000,4000,12000};constexpr float qs[EqEngine::kBandCount]={.8f,.8f,.85f,.9f,.9f,.85f,.75f};}
float EqEngine::Biquad::run(float x){float y=b0*x+z1;z1=b1*x-a1*y+z2;z2=b2*x-a2*y;return y;}void EqEngine::Biquad::clear(){z1=z2=0;}
EqEngine::EqEngine(float sr):sampleRate_(std::max(8000.0f,sr)){for(int i=0;i<kBandCount;++i){gains_[i].store(0);appliedGains_[i]=0;updateBand(i);}}
bool EqEngine::setBandGainDb(int band,float db){if(band<0||band>=kBandCount||!std::isfinite(db))return false;gains_[band].store(std::clamp(db,-9.0f,9.0f),std::memory_order_relaxed);return true;}
float EqEngine::bandGainDb(int band)const{return band<0||band>=kBandCount?0.0f:gains_[band].load(std::memory_order_relaxed);}
void EqEngine::updateBand(int band){float db=gains_[band].load(std::memory_order_relaxed),a=std::pow(10.0f,db/40.0f),w=2*pi*std::min(frequencies[band],sampleRate_*.45f)/sampleRate_,alpha=std::sin(w)/(2*qs[band]),cw=std::cos(w),a0=1+alpha/a;auto& f=filters_[band];f.b0=(1+alpha*a)/a0;f.b1=-2*cw/a0;f.b2=(1-alpha*a)/a0;f.a1=-2*cw/a0;f.a2=(1-alpha/a)/a0;appliedGains_[band]=db;}
void EqEngine::process(float* x,std::size_t n){if(!x)return;for(int b=0;b<kBandCount;++b)if(gains_[b].load(std::memory_order_relaxed)!=appliedGains_[b])updateBand(b);for(std::size_t i=0;i<n;++i){float y=x[i];for(auto& f:filters_)y=f.run(y);x[i]=std::clamp(y,-1.0f,1.0f);}}
void EqEngine::processStereo(float* x,std::size_t n,EqEngine& right){if(!x)return;for(int b=0;b<kBandCount;++b){if(gains_[b].load(std::memory_order_relaxed)!=appliedGains_[b])updateBand(b);if(right.gains_[b].load(std::memory_order_relaxed)!=right.appliedGains_[b])right.updateBand(b);}for(std::size_t i=0;i<n;++i){float l=x[2*i],r=x[2*i+1];for(auto& f:filters_)l=f.run(l);for(auto& f:right.filters_)r=f.run(r);x[2*i]=std::clamp(l,-1.0f,1.0f);x[2*i+1]=std::clamp(r,-1.0f,1.0f);}}
void EqEngine::reset(){for(auto& f:filters_)f.clear();}}
