plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.act2_ud1"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "es.iespoligonosur.tupesa"
        minSdk = 26          // H3: 26 PORQUE EL REPRODUCTOR USA AudioFocusRequest (ANDROID 8.0)
        versionCode = 3           // NÚMERO INTERNO: SIEMPRE SUBE (1 → 2 → 3...)
        versionName = "3.0"       // VERSIÓN QUE VE EL USUARIO: H3 CON MULTIMEDIA

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}