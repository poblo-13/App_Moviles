
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.example.pizzeriaapp.data"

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
}

dependencies {

    // Módulo compartido
    implementation(project(":utils"))

    // Base de datos Room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)

    // Generación de código Room mediante KSP
    ksp(libs.androidx.room.compiler)

    // Pruebas unitarias
    testImplementation(libs.junit)
}
