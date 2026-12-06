plugins {
    id("com.android.application")
}

android {
    namespace = "com.pk.movieaistudio"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.pk.movieaistudio"
        minSdk = 24
        targetSdk = 35
        versionCode = 2
        versionName = "1.1"
    }
}

dependencies {
    implementation("dev.ffmpegkit-maintained:ffmpeg-kit-full:8.1.9")
}
