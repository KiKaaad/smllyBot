plugins {
    kotlin("jvm")
}

group = "kikaaad.smlly"
version = "0.9.0-release"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))

    implementation("io.ktor:ktor-server-core:3.6.2")
    implementation("io.ktor:ktor-server-netty:3.6.2")
}

tasks.test {
    useJUnitPlatform()
}