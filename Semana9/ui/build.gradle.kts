
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.pizzeriaapp.ui"

    compileSdk {
        version = release(37)
    }

    defaultConfig {
        minSdk = 24
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
    }
}

dependencies {

    // Módulos internos
    implementation(project(":data"))
    implementation(project(":utils"))

    // Jetpack Compose y Material 3
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)

    // Arquitectura MVVM
    implementation(
        "androidx.lifecycle:lifecycle-viewmodel-ktx:2.11.1"
    )

    // Corrutinas y operaciones asíncronas
    implementation(
        "org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2"
    )

    // Pruebas unitarias
    testImplementation("junit:junit:4.13.2")
    testImplementation(
        "androidx.arch.core:core-testing:2.2.0"
    )
}
