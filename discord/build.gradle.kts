import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    "java-library"
    java
    kotlin("jvm") version "2.4.20"
}

group = "kikaaad.smlly"
version = "0.8.1-beta"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

repositories {
    mavenCentral()
}

tasks.jar {
    manifest {
        attributes["Main-Class"] = "com.kika.smllybot.Main"
    }
}

tasks.processResources {
    val projectVersion = project.version.toString()
    inputs.property("version", projectVersion)

    filesMatching("**/*.toml") {
        expand("version" to projectVersion)
    }
}

tasks.withType<KotlinCompile> {
    compilerOptions {
        freeCompilerArgs.add("-java-parameters")
    }
}

dependencies {
    implementation(project(":common"))
    implementation("org.jetbrains.lets-plot:lets-plot-kotlin-jvm:4.15.0")
    implementation("net.dv8tion:JDA:6.7.0")
    implementation("club.minnced:jda-ktx:0.15.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
    implementation(libs.org.jetbrains.kotlin.kotlin.stdlib.jdk8)
    testImplementation(libs.org.jetbrains.kotlin.kotlin.test)
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.add("--enable-preview")
}