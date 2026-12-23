plugins {
    java
    id("com.gradleup.shadow") version "9.3.1"
}

group = "dev.tinysx"
version = "1.0.3"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.extendedclip.com/releases/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
    compileOnly("me.clip:placeholderapi:2.11.6")
    // The plugins the modules bridge are paid / not on Maven: put their jars in libs/ (not committed).
    compileOnly(fileTree("libs") { include("*.jar") })
    implementation("org.bstats:bstats-bukkit:3.2.1")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

tasks {
    compileJava {
        options.release.set(21)
        options.encoding = "UTF-8"
    }
    shadowJar {
        archiveClassifier.set("")
        configurations = project.configurations.runtimeClasspath.map { setOf(it) }
        dependencies {
            // only bStats goes into the jar
            exclude { it.moduleGroup != "org.bstats" }
        }
        // bStats in our own package, so it can't clash with other plugins' copies
        relocate("org.bstats", "dev.tinysx.gameuibridge.bstats")
    }
    build {
        dependsOn(shadowJar)
    }
    jar {
        archiveClassifier.set("plain")
    }
    processResources {
        val v = project.version.toString()
        inputs.property("version", v)
        filesMatching("plugin.yml") { expand("version" to v) }
    }
}
