// Root build file. Each module (users-service, unifinanzas-service) has its
// own Spring Boot application and its own build.gradle.kts — this file only
// declares shared plugin versions so both modules stay in sync.
plugins {
    kotlin("jvm") version "2.0.21" apply false
    kotlin("plugin.spring") version "2.0.21" apply false
    kotlin("plugin.jpa") version "2.0.21" apply false
    id("org.springframework.boot") version "3.3.5" apply false
}

allprojects {
    group = "com.unifinanzas"
    version = "0.1.0"
}
