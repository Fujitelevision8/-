plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "jp.example.decentvideo"
    compileSdk = 36

    defaultConfig {
        applicationId = "jp.example.decentvideo"
        minSdk = 29
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    kotlin {
        jvmToolchain(21)
    }
}

dependencies {
    implementation("com.decent:usb-audio-driver:0.1.0")
    implementation("com.decent:usb-audio-wrapper-media3:0.1.0")

    implementation("androidx.core:core-ktx:1.18.0")
    implementation("androidx.activity:activity-ktx:1.12.0")

    implementation("androidx.media3:media3-exoplayer:1.9.3")
    implementation("androidx.media3:media3-ui:1.9.3")

    // FFmpeg extension is used as a decoder fallback for formats/codecs
    // not handled by the platform decoder. This is the dependency specified
    // by the decent-player integration guide.
    implementation("org.jellyfin.media3:media3-ffmpeg-decoder:1.9.0+1")
}
