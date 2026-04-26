@file:Suppress("DEPRECATION")


plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.tdaproject"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.example.tdaproject"
        minSdk = 26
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
    buildFeatures {
        compose = true
    }

    packagingOptions {
        resources {
            // Option 1: Exclude the file completely
            excludes += "META-INF/kotlin-jupyter-libraries/libraries.json"
            excludes += "META-INF/kotlin-jupyter-libraries/libraries.jar"
            excludes += "META-INF/thirdparty-LICENSE"
            excludes += "META-INF/DEPENDENCIES"



            // Option 2: Pick the first occurrence (optional alternative)
            // pickFirsts += "META-INF/kotlin-jupyter-libraries/libraries.json"
        }
    }
}

dependencies {
// Multik in pure Kotlin mode (Android-safe)
    implementation("org.jetbrains.kotlinx:multik-core:0.2.3")
    implementation("org.jetbrains.kotlinx:multik-kotlin:0.2.3")

// Kotlin Statistics (works from Maven Central)
    implementation("org.nield:kotlin-statistics:1.2.1")

// Optional: Apache Commons Math for distance calculations
    implementation("org.apache.commons:commons-math3:3.6.1")


    // Data handling
    implementation(libs.dataframe)

    // Math utilities (for distance calculations)
    implementation(libs.kmath.core)

    // Visualization
    implementation(libs.kandy.lets.plot)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.camera.effects)
    implementation(libs.androidx.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}