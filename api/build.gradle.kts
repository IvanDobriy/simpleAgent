plugins {
    application
    kotlin("jvm") version "2.2.21"
    id("org.springframework.boot") version "3.2.12"
    id("io.spring.dependency-management") version "1.1.6"
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(17))
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.security:spring-security-crypto")
    implementation("org.hibernate.orm:hibernate-community-dialects")
    // Flyway 10 includes SQLite support in flyway-core.
    implementation("org.flywaydb:flyway-core:10.20.1")
    runtimeOnly("org.xerial:sqlite-jdbc:3.44.1.0")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

application {
    mainClass.set("com.example.userapi.UserApiApplication")
}

tasks.test {
    useJUnitPlatform()
}
