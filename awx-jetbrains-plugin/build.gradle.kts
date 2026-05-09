plugins {
    id("java")
    // Target Kotlin 2.1+ for better Java 21 support
    id("org.jetbrains.kotlin.jvm") version "2.3.0"
    // The NEW plugin ID for the 2.x series
    id("org.jetbrains.intellij.platform") version "2.3.0"
}

group = "training.crunchydevops"
version = "0.1"

repositories {
    mavenCentral()

    // Required for the new 2.x plugin to find IntelliJ artifacts
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        // Targets your specific Build #IU-261.23567.138
        intellijIdeaUltimate("2026.1.1")

        // Essential tools for modern plugin development
        instrumentationTools()
        pluginVerifier()
    }
    
    // Add missing dependencies
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.google.code.gson:gson:2.10.1")
}

// Configure Java and Kotlin to use version 21
kotlin {
    jvmToolchain (21)
}

tasks {
    // Ensure the compiled bytecode is compatible with Java 21
    withType<JavaCompile> {
        sourceCompatibility = "21"
        targetCompatibility = "21"
    }

    patchPluginXml {
        // Matches the 261 build branch for 2026.1.1
        sinceBuild.set("261")
        //untilBuild.set("261.*")
    }

    signPlugin {
        certificateChain.set(System.getenv("CERTIFICATE_CHAIN"))
        privateKey.set(System.getenv("PRIVATE_KEY"))
        password.set(System.getenv("PRIVATE_KEY_PASSWORD"))
    }

    publishPlugin {
        token.set(System.getenv("PUBLISH_TOKEN"))
    }
}