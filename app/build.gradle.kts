
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.mylittleprogress"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.mylittleprogress"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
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
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)

    implementation(libs.androidx.lifecycle.runtime)
    implementation(libs.androidx.activity.ktx)

    ksp(libs.room.compiler)
}
