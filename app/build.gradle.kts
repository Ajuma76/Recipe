import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlin.serialization)
}

// ── Load local.properties ──────────────────────────────────────────────────────
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) load(file.inputStream())
}

android {
    namespace = "com.example.recipe"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.recipe"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"


        buildConfigField(
            "String",
            "SPOONACULAR_API_KEY",
            "\"${localProperties.getProperty("SPOONACULAR_API_KEY", "")}\""
        )

    }

    buildTypes {
        debug {
            isDebuggable = true
        }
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

    // Add this: Configure Kotlin to use the same JVM target
    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }

}


dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    //room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    //datastore
    implementation(libs.androidx.datastore.preferences)

    //Compose Navigation - Type-safe navigation between screens
    implementation(libs.androidx.navigation.compose)

    // ViewModel Compose - State management for Compose screens
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    // Coil - Image loading optimized for Compose
    // Efficient recipe image loading with caching
    implementation(libs.coil.compose)

    // JSON converter with kotlinx.serialization
    implementation(libs.retrofit.kotlinx.serialization)

    // Core Retrofit
    implementation(libs.retrofit)

    implementation(libs.okhttp)
    // For debug logging (HttpLoggingInterceptor)
    debugImplementation(libs.okhttp.logging.interceptor)   // ← usually only in debug
    // or: implementation(libs.okhttp.logging.interceptor) if you want it always

    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)   // for Dispatchers.Main

    //serialization
    implementation(libs.kotlinx.serialization.json)

    implementation(libs.androidx.work.runtime.ktx)

    implementation(libs.androidx.compose.material.icons.extended)


}