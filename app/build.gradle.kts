plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.ksp)
    kotlin("plugin.serialization") version "1.8.0"
    id("kotlin-kapt")
}

android {
    namespace = "com.scm.scm"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.scm.scm"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "0.1-beta"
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
    buildFeatures {
        compose = true
    }
}

dependencies {


    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    //constraint layout
    implementation("androidx.constraintlayout:constraintlayout-compose:1.1.0")

    //splash screen
    implementation("androidx.core:core-splashscreen:1.0.1")

    //icons extended
    implementation(libs.androidx.material.icons.extended)

    // navigation
    implementation(libs.androidx.navigation.compose)

    // lottie
    implementation(libs.lottie)

    // Retrofit
    implementation(libs.retrofit2.kotlinx.serialization.converter)
    implementation(libs.retrofit)
    implementation(libs.coil.compose)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.gson)


    // lifecycle - viewmodel
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    // timber - logger
    implementation(libs.timber)

    // room - db orm
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)


    // datastore
    implementation(libs.androidx.datastore.preferences)
    // proto dont need now
//    implementation(libs.androidx.datastore)

    // coil
    implementation(libs.coil3.coil.compose)
    implementation(libs.coil.video)

    // kotlin serialization
    implementation(libs.kotlinx.serialization.json.v150)

    //Bouncy Castle
    implementation(libs.bcprov.jdk18on)

    //emoji
    implementation(libs.androidx.emoji2)
    implementation(libs.androidx.emoji2.bundled)

    //camera view
    val cameraxVersion = "1.4.2"
    implementation("androidx.camera:camera-core:${cameraxVersion}")
    implementation("androidx.camera:camera-camera2:${cameraxVersion}")
    implementation("androidx.camera:camera-view:${cameraxVersion}")
    implementation("androidx.camera:camera-lifecycle:$cameraxVersion")

    // If you want to additionally use the CameraX VideoCapture library
    implementation("androidx.camera:camera-video:${cameraxVersion}")
    // If you want to additionally use the CameraX View class
    // If you want to additionally add CameraX ML Kit Vision Integration
    implementation("androidx.camera:camera-mlkit-vision:${cameraxVersion}")
    // If you want to additionally use the CameraX Extensions library
    implementation("androidx.camera:camera-extensions:${cameraxVersion}")

    // exoPlayer
    implementation("androidx.media3:media3-exoplayer:1.6.1")
    implementation("androidx.media3:media3-ui:1.6.1")


    //network
    //serialize out json data to kotlin data object
    // it provides classes and libraries to make api request
//    implementation (libs.retrofit)
//    implementation (libs.retrofit2.converter.gson)
//    kapt(libs.retrofit2.converter.gson)


    // Retrofit
    implementation ("com.squareup.retrofit2:retrofit:2.9.0")

    // Gson Converter for Retrofit
    implementation ("com.squareup.retrofit2:converter-gson:2.9.0")

    // Gson (used by the converter)
    implementation ("com.google.code.gson:gson:2.8.8")

}