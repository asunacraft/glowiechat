import org.bxteam.runserver.ServerType

plugins {
    java
    id("org.bxteam.runserver") version "1.2.2"
}

group = "net.asunacraft.glowiechat"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
    mavenLocal()
}

dependencies {
    compileOnly(libs.spigot.api)
    compileOnly(libs.sqlite.jdbc)
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(8)
    }
}

val serverJavaLauncher = javaToolchains.launcherFor(java.toolchain)

tasks {
    runServer {
        javaLauncher.set(serverJavaLauncher)
        serverType(ServerType.PAPER)
        serverVersion("1.12.2")
        noGui(true)
        acceptMojangEula()
    }
}

tasks.processResources {
    expand(mapOf("version" to project.version))
}
