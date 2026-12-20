

plugins {
    kotlin("jvm") version "2.4.20"
    id("org.jetbrains.compose") version "1.13.0"
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.20"
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    google()
    mavenCentral()
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material)

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")


    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(25)
}

compose.desktop {
    application {
        mainClass = "org.example.MainKt"
    }
}

tasks.test {
    useJUnitPlatform()
}

