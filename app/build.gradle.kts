plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.ksp)
    kotlin("plugin.serialization") version "1.8.0"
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
    implementation (libs.bcprov.jdk18on)

    //emoji
//    implementation ("com.github.Abhimanyu14:compose-emoji-picker:1.0.0-alpha16")
//    implementation ("com.github.Abhimanyu14:emoji-core:1.0.13")
//    val emojiVersion = "1.5.0"
//    implementation ("androidx.emoji2:emoji2:$emojiVersion")
//    implementation ("androidx.emoji2:emoji2-views:$emojiVersion")
//    implementation ("androidx.emoji2:emoji2-views-helper:$emojiVersion")
//    implementation ("androidx.emoji2:emoji2-emojipicker:1.5.0")

    implementation("androidx.emoji2:emoji2:1.2.0")
    implementation("androidx.emoji2:emoji2-bundled:1.2.0")



}