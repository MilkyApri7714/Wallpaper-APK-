plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.chibiwallpaper"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.chibiwallpaper"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "0.2-stage2"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    // Cubism SDK for Java sẽ được thêm ở Giai đoạn 3 (Phần 2)
    // Gemini / network client sẽ được thêm ở Giai đoạn 6 (Phần 4)
}
