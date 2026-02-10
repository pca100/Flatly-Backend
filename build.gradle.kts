val kotlin_version: String by project
val logback_version: String by project

plugins {
    kotlin("jvm") version "2.2.21"
    id("io.ktor.plugin") version "3.3.3"
    id("org.jetbrains.kotlin.plugin.serialization") version "2.2.21"
}

group = "com.ProjV"
version = "0.0.1"

application {
    mainClass = "io.ktor.server.netty.EngineMain"
}

dependencies {

    val exposedVersion = "0.52.0"
    val ktor_version: String by project

    // 1. KTOR: Server engine and basic plugins
    implementation("io.ktor:ktor-server-core")
    implementation("io.ktor:ktor-server-content-negotiation")
    implementation("io.ktor:ktor-serialization-kotlinx-json")
    implementation("io.ktor:ktor-server-netty")
    implementation("ch.qos.logback:logback-classic:$logback_version")
    implementation("io.ktor:ktor-server-config-yaml")

    // 2. EXPOSED: Our ORM
    implementation("org.jetbrains.exposed:exposed-core:${exposedVersion}")
    implementation("org.jetbrains.exposed:exposed-jdbc:${exposedVersion}")
    implementation("org.jetbrains.exposed:exposed-dao:${exposedVersion}")
    implementation("org.jetbrains.exposed:exposed-java-time:${exposedVersion}")
    implementation("org.jetbrains.kotlin:kotlin-stdlib-jdk8")

    // 3. DATABASE: MySQL driver
    implementation("mysql:mysql-connector-java:8.0.29")

    // 4. AUTHENTICATION AND SESSIONS
    implementation("io.ktor:ktor-server-auth-jvm:$ktor_version")
    implementation("io.ktor:ktor-server-sessions-jvm:${ktor_version}")
    implementation("io.ktor:ktor-server-host-common-jvm:$ktor_version")

    // 5. PASSWORD HASHING
    implementation("org.mindrot:jbcrypt:0.4")

    // 6. MYSQL CONNECTOR
    implementation("com.mysql:mysql-connector-j:8.3.0")

    // 7. ENVIRONMENT VARIABLES
    implementation("io.github.cdimascio:dotenv-kotlin:6.4.1")

    // 8. KTOR CLIENT (para llamadas HTTP a Firebase)
    implementation("io.ktor:ktor-client-core:$ktor_version")
    implementation("io.ktor:ktor-client-cio:$ktor_version")
    implementation("io.ktor:ktor-client-content-negotiation:$ktor_version")

    // 9. TESTING
    testImplementation("io.ktor:ktor-server-test-host")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit:$kotlin_version")

    // 10. ANGULAR NEEDED
    implementation("io.ktor:ktor-server-cors:${ktor_version}")
    implementation("io.ktor:ktor-server-auth:${ktor_version}")
}