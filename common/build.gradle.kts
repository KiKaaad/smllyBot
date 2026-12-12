plugins {
    "java-library"
    kotlin("jvm")
}

group = "kikaaad.smlly"
version = "0.9.0-release"

kotlin {
    jvmToolchain(25)
}

repositories {
    mavenCentral()
}

dependencies {
    api("org.springframework:spring-jdbc:7.0.9")
    api("com.zaxxer:HikariCP:7.1.0")
    api("com.electronwill.night-config:toml:3.9.0")
    api("com.google.code.gson:gson:2.14.0")
    api("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
    api("ch.qos.logback:logback-classic:1.6.4")
    api("ch.qos.logback:logback-core:1.6.4")
    api("net.dv8tion:JDA:6.7.0")

    implementation("org.jetbrains.exposed:exposed-kotlin-datetime:1.6.1")
    implementation(kotlin("reflect"))
    implementation(libs.exposed.core)
    implementation(libs.exposed.jdbc)
    implementation("org.flywaydb:flyway-core:13.12.0")
    implementation("org.flywaydb:flyway-database-postgresql:13.12.0")
    implementation("org.postgresql:postgresql:42.7.13")
    implementation(libs.org.jetbrains.kotlin.kotlin.stdlib.jdk8)

    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}