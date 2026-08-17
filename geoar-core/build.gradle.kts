plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.noha.geoar.core"
    compileSdk = 37

    defaultConfig {
        minSdk = 24
        consumerProguardFiles("consumer-rules.pro")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.google.ar.core)
    implementation(libs.google.play.services.auth)
    implementation(libs.sceneform)
    api(libs.kotlinx.coroutines.core)
    testImplementation(libs.junit)
}
