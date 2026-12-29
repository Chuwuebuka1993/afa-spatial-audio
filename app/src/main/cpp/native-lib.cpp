#include <jni.h>
#include <memory>
#include <mutex>
#include "audio_engine.h"
namespace{std::unique_ptr<afa::AudioEngine> engine;std::mutex mutex;}
extern "C" JNIEXPORT jstring JNICALL Java_com_afa_spatialaudio_MainActivity_nativeStatus(JNIEnv* e,jobject){std::lock_guard<std::mutex> l(mutex);const char* s=engine&&engine->isRunning()?"Oboe output active · test tone · EQ · limiter":"Audio output stopped · ready";return e->NewStringUTF(s);}
extern "C" JNIEXPORT jboolean JNICALL Java_com_afa_spatialaudio_MainActivity_nativeStartAudio(JNIEnv*,jobject){std::lock_guard<std::mutex> l(mutex);if(!engine)engine=std::make_unique<afa::AudioEngine>();return engine->start()?JNI_TRUE:JNI_FALSE;}
extern "C" JNIEXPORT void JNICALL Java_com_afa_spatialaudio_MainActivity_nativeStopAudio(JNIEnv*,jobject){std::lock_guard<std::mutex> l(mutex);if(engine)engine->stop();}
extern "C" JNIEXPORT jboolean JNICALL Java_com_afa_spatialaudio_MainActivity_nativeSetBand(JNIEnv*,jobject,jint band,jfloat db){std::lock_guard<std::mutex> l(mutex);if(!engine||!engine->isRunning())return JNI_FALSE;return engine->setBandGainDb(band,db)?JNI_TRUE:JNI_FALSE;}
extern "C" JNIEXPORT jboolean JNICALL Java_com_afa_spatialaudio_MainActivity_nativeApplyGenre(JNIEnv*,jobject,jint index){std::lock_guard<std::mutex> l(mutex);if(!engine||!engine->isRunning())return JNI_FALSE;return engine->applyGenrePreset(index)?JNI_TRUE:JNI_FALSE;}
