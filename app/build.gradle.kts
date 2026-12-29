plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
 namespace="com.afa.spatialaudio";compileSdk=35
 buildFeatures { prefab=true }
 defaultConfig { applicationId="com.afa.spatialaudio";minSdk=26;targetSdk=35;versionCode=4;versionName="0.2.1";externalNativeBuild { cmake { cppFlags += "-std=c++17";arguments += "-DANDROID_STL=c++_shared" } } }
 externalNativeBuild { cmake { path=file("src/main/cpp/CMakeLists.txt");version="3.22.1" } }
 buildTypes { release { isMinifyEnabled=false } }
}
dependencies { implementation("com.google.oboe:oboe:1.11.2") }
