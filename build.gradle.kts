plugins {
    alias(libs.plugins.android.application) apply false
    // Only on the classpath, to use a newer Kotlin than the one bundled with AGP.
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
}
