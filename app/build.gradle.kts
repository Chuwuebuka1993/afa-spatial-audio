plugins { id("com.android.application"); id("org.jetbrains.kotlin.android"); id("org.jetbrains.kotlin.plugin.compose") }
android {
 namespace="com.afa.spatialaudio";compileSdk=35
 buildFeatures { prefab=true; compose=true }
 compileOptions { sourceCompatibility=JavaVersion.VERSION_17; targetCompatibility=JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget="17" }
 defaultConfig { applicationId="com.afa.spatialaudio";minSdk=26;targetSdk=35;versionCode=6;versionName="0.4.0";externalNativeBuild { cmake { cppFlags += "-std=c++17";arguments += "-DANDROID_STL=c++_shared" } } }
 externalNativeBuild { cmake { path=file("src/main/cpp/CMakeLists.txt");version="3.22.1" } }
 buildTypes { release { isMinifyEnabled=false } }
}
dependencies {
 implementation(platform("androidx.compose:compose-bom:2024.12.01"))
 implementation("androidx.compose.material3:material3")
 implementation("androidx.activity:activity-compose:1.9.3")
 implementation("androidx.navigation:navigation-compose:2.8.5")
 implementation("com.google.oboe:oboe:1.11.2")
 implementation("com.google.mlkit:translate:17.0.3")
 testImplementation("junit:junit:4.13.2")
}
