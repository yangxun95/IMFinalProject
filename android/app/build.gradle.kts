// App 模組設定 / App module configuration
plugins {
    id("com.android.application")
}

android {
    namespace = "com.imfinal.outdoormap"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.imfinal.outdoormap"
        minSdk = 26          // Android 8.0 以上 / Android 8.0+
        targetSdk = 35
        versionCode = 1
        versionName = "0.1"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    // 新增套件前請先在群組討論，避免版本衝突 / Discuss in the group before adding libraries
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.core:core:1.13.1")
}
