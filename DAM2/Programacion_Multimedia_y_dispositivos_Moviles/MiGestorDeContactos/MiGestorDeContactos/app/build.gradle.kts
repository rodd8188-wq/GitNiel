plugins {
    alias(libs.plugins.android.application)

    id("com.google.devtools.ksp") version "2.3.9" // procesa las anotaciones de Room
}

android {
    namespace = "com.example.migestordecontactos"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.migestordecontactos"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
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

    val room_version = "3.0.3" // versión estable de Room 3
    implementation("androidx.room3:room3-runtime:$room_version") // la librería de Room
    ksp("androidx.room3:room3-compiler:$room_version")           // genera el código del DAO
    implementation("androidx.sqlite:sqlite-bundled:2.6.0")       // driver de SQLite (si falla esta versión, usa la que te sugiera Android Studio)
    implementation("androidx.recyclerview:recyclerview:1.3.2")   // tu lista de contactos
}