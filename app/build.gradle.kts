// SPDX-License-Identifier: EUPL-1.2
plugins {
    alias(libs.plugins.android.application)
}

// Firma de la versión publicada: la clave llega por variables de entorno (secretos de GitHub
// Actions o del equipo que la publica). Sin ellas, el APK de release queda sin firmar, que es lo
// que espera F-Droid (firma él).
val releaseKeystore = System.getenv("GESTOS_KEYSTORE")?.let(::file)?.takeIf { it.exists() }

android {
    namespace = "io.github.eliaxs1900.gestos"
    compileSdk = 37

    defaultConfig {
        applicationId = "io.github.eliaxs1900.gestos"
        minSdk = 30
        targetSdk = 37
        versionCode = 2
        versionName = "2.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (releaseKeystore != null) {
            create("release") {
                storeFile = releaseKeystore
                storePassword = System.getenv("GESTOS_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("GESTOS_KEY_ALIAS")
                keyPassword = System.getenv("GESTOS_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.findByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // F-Droid pide que el APK no lleve el bloque de dependencias firmado por Google.
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }
}

// Todos los avisos de javac son errores: el código de la app es pequeño y debe quedar limpio.
tasks.withType<JavaCompile>().configureEach {
    // Todos los avisos son errores, salvo «classfile»: habla de las clases ya compiladas de
    // AndroidX Test, no de este código.
    options.compilerArgs.addAll(listOf("-Xlint:all", "-Xlint:-classfile", "-Werror"))
}

dependencies {
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.ext.junit)
    constraints {
        // AndroidX Test 1.5 pide versiones antiguas de estas bibliotecas; con las nuevas funciona
        // igual, y son las que ya están en la caché de Gradle (se compila sin red).
        androidTestImplementation(libs.androidx.annotation)
        androidTestImplementation(libs.androidx.annotation.experimental)
        androidTestImplementation(libs.androidx.lifecycle.common)
        androidTestImplementation(libs.kotlin.stdlib)
    }
}
