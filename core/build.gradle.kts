plugins {
    java
    application
}

// Pin the JDK so the build is identical on every machine.
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("io.aeron:aeron-driver:1.44.1")
    implementation("io.aeron:aeron-client:1.44.1")

    testImplementation(platform("org.junit:junit-bom:5.11.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

application {
    mainClass = "exchange.Hello"
}

tasks.test {
    useJUnitPlatform()
}

// Aeron touches internal JDK APIs; required on Java 21.
val aeronJvmArgs = listOf("--add-opens", "java.base/sun.nio.ch=ALL-UNNAMED")

tasks.register<JavaExec>("runSubscriber") {
    group = "application"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass = "exchange.transport.EchoSubscriber"
    jvmArgs = aeronJvmArgs
}
tasks.register<JavaExec>("runPublisher") {
    group = "application"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass = "exchange.transport.EchoPublisher"
    jvmArgs = aeronJvmArgs
}
