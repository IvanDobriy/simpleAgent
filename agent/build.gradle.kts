plugins {
    application
    kotlin("jvm") version "1.9.25"
}

repositories {
    mavenCentral()
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(17))
}

dependencies {
    implementation("dev.langchain4j:langchain4j:1.24.1")
    implementation("dev.langchain4j:langchain4j-open-ai:1.24.1")
    implementation("com.fasterxml.jackson.core:jackson-databind:2.23.0")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.23.0")
    runtimeOnly("org.slf4j:slf4j-nop:2.0.20")
}

application {
    mainClass.set("com.example.agent.AgentApplication")
}

tasks.withType<JavaExec>().configureEach {
    standardInput = System.`in`
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.add("-parameters")
}
