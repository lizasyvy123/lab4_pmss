plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("org.jetbrains.kotlin.kapt") // Плагін для Room
}

android {
    namespace = "dev.syvytska.lab4"
    compileSdk = 36

    defaultConfig {
        applicationId = "dev.syvytska.lab4"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // Room — локальна база даних SQLite
    implementation("androidx.room:room-runtime:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")

    // Корутини — асинхронний запис у БД
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    // Для графіка
    implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")
    // Для lifecycleScope (корутини прив’язані до життєвого циклу Activity)
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.4")

}
