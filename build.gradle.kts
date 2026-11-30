// Top-level build file. AGP 9 has built-in Kotlin support; the kotlin-android entry
// below only pins the Kotlin version on the classpath (it is not applied to modules).
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
}
