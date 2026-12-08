// Pure Kotlin module. It must not depend on Android, so a desktop or CLI tool can reuse the engine.
plugins {
    alias(libs.plugins.kotlin.jvm)
}

// Target Java 17 bytecode so the Android modules can consume it, using whatever JDK runs Gradle.
java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}
kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    testImplementation(libs.junit)
}
