// Top-level build file where you can add configuration options common to all sub-projects/modules.
buildscript {
    dependencies {
        classpath("com.google.devtools.ksp:symbol-processing-gradle-plugin:2.3.1")
    }
}
plugins {
    alias(libs.plugins.android.application) apply false
}