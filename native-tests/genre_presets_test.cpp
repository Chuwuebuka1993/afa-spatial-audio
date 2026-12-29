#include <cassert>
#include <cmath>
#include <iostream>
#include "audio_presets.h"
int main(){
 using namespace afa;
 assert(kGenrePresetCount>=15);
 assert(findGenrePreset("Worship")!=nullptr);
 assert(findGenrePreset("Amapiano")!=nullptr);
 assert(findGenrePreset("Afrobeats")!=nullptr);
 assert(findGenrePreset("Igbo Highlife")!=nullptr);
 assert(findGenrePreset("unknown genre")==nullptr);
 for(int i=0;i<kGenrePresetCount;++i){const auto& p=kGenrePresets[i];assert(p.name&&p.name[0]);for(float db:p.gainDb)assert(std::isfinite(db)&&db>=-9.0f&&db<=9.0f);}
 std::cout<<"PASS: genre profiles are discoverable and EQ gains remain within configured bounds\n";
}
