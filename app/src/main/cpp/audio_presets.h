#pragma once
#include <cstring>
namespace afa {
struct GenrePreset { const char* name; float gainDb[7]; };
inline constexpr GenrePreset kGenrePresets[] = {
 {"Worship",{1.0f,1.0f,0.5f,0.0f,0.8f,1.0f,0.5f}},
 {"Praise",{2.0f,1.5f,1.0f,0.0f,1.0f,1.5f,1.0f}},
 {"Gospel",{1.5f,1.0f,1.0f,-0.5f,1.0f,1.5f,1.0f}},
 {"Reggae",{2.0f,1.5f,1.5f,0.0f,-0.5f,0.5f,0.5f}},
 {"Igbo Highlife",{1.5f,1.0f,1.0f,0.5f,1.0f,1.0f,1.0f}},
 {"Afrobeat",{2.0f,1.5f,1.0f,0.0f,0.5f,1.5f,1.0f}},
 {"Afrobeats",{2.0f,1.5f,1.5f,-0.5f,0.5f,1.5f,1.0f}},
 {"Amapiano",{2.5f,2.0f,1.5f,-0.5f,0.0f,1.0f,1.0f}},
 {"Afro-fusion",{1.5f,1.0f,1.0f,0.0f,0.5f,1.0f,1.0f}},
 {"Hip-hop",{2.0f,1.5f,1.0f,-1.0f,0.0f,1.0f,1.0f}},
 {"R&B",{1.0f,1.0f,0.5f,0.0f,1.0f,1.0f,1.5f}},
 {"Acoustic",{0.5f,0.0f,0.0f,0.5f,1.0f,1.0f,0.5f}},
 {"Choir",{0.5f,0.0f,0.0f,0.5f,1.5f,1.0f,0.5f}},
 {"Spoken word",{0.0f,0.0f,0.0f,0.0f,1.0f,1.5f,0.5f}},
 {"Classical",{0.0f,0.0f,0.0f,0.0f,0.5f,0.5f,0.5f}},
 {"Custom / Flat",{0.0f,0.0f,0.0f,0.0f,0.0f,0.0f,0.0f}}
};
inline constexpr int kGenrePresetCount=static_cast<int>(sizeof(kGenrePresets)/sizeof(kGenrePresets[0]));
inline const GenrePreset* findGenrePreset(const char* name){if(!name)return nullptr;for(const auto& p:kGenrePresets)if(std::strcmp(p.name,name)==0)return &p;return nullptr;}
}
