plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.jumphelper"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.jumphelper"
        minSdk = 30
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
}
