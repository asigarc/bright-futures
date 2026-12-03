// Top-level build file where you can add configuration options common to all sub-projects/modules.

plugins {
    // Plugin de Google Services para Firebase (versión corregida)
    id("com.google.gms.google-services") version "4.4.2" apply false

    // Plugins principales de Android y Kotlin (usando alias de tu catálogo de versiones)
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
}
