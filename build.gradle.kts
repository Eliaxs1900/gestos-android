// SPDX-License-Identifier: EUPL-1.2

// El plugin de Android (AGP 9) trae el de Kotlin aunque la app esté escrita solo en Java. Se fija
// su versión en la del catálogo (gradle/libs.versions.toml) para que todas las compilaciones usen
// la misma, también sin red.
buildscript {
    dependencies {
        constraints {
            classpath(libs.kotlin.gradle.plugin)
        }
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
}
