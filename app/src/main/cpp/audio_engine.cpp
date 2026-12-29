#include "audio_engine.h"
namespace afa {
AudioEngine::~AudioEngine(){stop();}
bool AudioEngine::start(){if(running_.load())return true;oboe::AudioStreamBuilder b;b.setDirection(oboe::Direction::Output)->setPerformanceMode(oboe::PerformanceMode::LowLatency)->setSharingMode(oboe::SharingMode::Shared)->setFormat(oboe::AudioFormat::Float)->setChannelCount(oboe::ChannelCount::Stereo)->setSampleRate(48000)->setUsage(oboe::Usage::Media)->setContentType(oboe::ContentType::Music)->setDataCallback(this);auto result=b.openStream(stream_);if(result!=oboe::Result::OK||!stream_){stream_.reset();return false;}float sr=static_cast<float>(stream_->getSampleRate());leftEq_=std::make_unique<EqEngine>(sr);rightEq_=std::make_unique<EqEngine>(sr);tone_.reset();if(stream_->requestStart()!=oboe::Result::OK){stream_->close();stream_.reset();leftEq_.reset();rightEq_.reset();return false;}running_.store(true);return true;}
void AudioEngine::stop(){running_.store(false);if(stream_){stream_->requestStop();stream_->close();stream_.reset();}leftEq_.reset();rightEq_.reset();}
bool AudioEngine::setBandGainDb(int b,float db){if(!leftEq_||!rightEq_)return false;return leftEq_->setBandGainDb(b,db)&&rightEq_->setBandGainDb(b,db);}
bool AudioEngine::isRunning()const{return running_.load();}
oboe::DataCallbackResult AudioEngine::onAudioReady(oboe::AudioStream* stream,void* data,int32_t frames){auto* out=static_cast<float*>(data);if(!out||frames<=0||!stream||!leftEq_||!rightEq_)return oboe::DataCallbackResult::Stop;tone_.render(out,static_cast<std::size_t>(frames),static_cast<float>(stream->getSampleRate()));leftEq_->processStereo(out,static_cast<std::size_t>(frames),*rightEq_);return oboe::DataCallbackResult::Continue;}
}
