plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.kotlinAndroid)
    alias(libs.plugins.googleDevtoolsKsp)
    alias(libs.plugins.googleDaggerHiltAndroid)
    alias(libs.plugins.composeCompiler)
    id("kotlinx-serialization")
}

android {
    namespace = "com.zelgius.match_making"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.zelgius.match_making"
        minSdk = 30
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}
kotlin.sourceSets.all {
    languageSettings.optIn("kotlin.RequiresOptIn")
}


kotlin {
    jvmToolchain(17)
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtimeKtx)
    implementation(libs.androidx.emoji2.bundled)
    implementation(libs.google.material)

    // Room
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.room.paging)

    // Compose
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material3.android)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.ui.util)
    implementation(libs.androidx.lifecycle.runtimeCompose)

    // Navigation
    implementation(libs.androidx.navigation.compose)

    //Paging
    implementation(libs.androidx.paging.runtimeKtx)
    implementation(libs.androidx.paging.compose)

    //Hilt
    implementation(libs.google.dagger.hilt.android)
    ksp(libs.google.dagger.hilt.compiler)
    ksp(libs.androidx.hilt.compiler)
    implementation(libs.androidx.hilt.navigationCompose)

    // Retrofit
    implementation(libs.retrofit) // Or use a direct version: "com.squareup.retrofit2:retrofit:2.11.0"
    implementation(libs.retrofit.converter.kotlinx.serialization) // Or: "com.squareup.retrofit2:converter-kotlinx-serialization:1.0.0"

    // Kotlin Serialization
    implementation(libs.kotlinx.serialization.json) // Or: "org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3"

    implementation(libs.androidx.constraintlayout.compose)
    // OkHttp (Retrofit includes a transitive dependency on OkHttp,
    // but you might want to add it explicitly for BOM or specific features like logging)
    implementation(platform(libs.okhttp.bom)) // Or: "com.squareup.okhttp3:okhttp-bom:4.12.0"
    implementation(libs.okhttp)               // Or: "com.squareup.okhttp3:okhttp"
    implementation(libs.okhttp.logging.interceptor) // Optional: For logging network requests
    implementation(libs.coil.compose)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    testImplementation(libs.androidx.room.testing)
}
