// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false  // ← apply false здесь
    alias(libs.plugins.kotlin.android) apply false       // ← apply false здесь
    alias(libs.plugins.kotlin.compose) apply false       // ← apply false здесь
    alias(libs.plugins.google.gms) apply false           // ← apply false здесь
}