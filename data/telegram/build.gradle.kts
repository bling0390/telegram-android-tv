plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.lingbin.telegramtv.data.telegram"
    compileSdk = 36

    defaultConfig {
        minSdk = 23
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(project(":core:domain"))
    implementation(project(":core:tdlib"))
    implementation(libs.kotlinx.coroutines.core)
}
