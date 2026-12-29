pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        maven("https://maven.fabricmc.net/")
        maven("https://maven.neoforged.net/releases/")
        maven("https://maven.minecraftforge.net/")
        maven("https://maven.kikugie.dev/releases")
        maven("https://maven.kikugie.dev/snapshots")
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.10.1"
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "Swiftstring"

include("core", "paper")

stonecutter {
    create(rootProject) {
        fun match(project: String, vararg loaders: String, version: String = project) {
            for (loader in loaders) {
                version("$project-$loader", version).buildscript("build.$loader.gradle.kts")
            }
        }

        match("1.21.1", "fabric", "neoforge", "forge")
        match("1.21.4", "fabric", "neoforge", "forge")
        match("1.21.5", "forge")
        match("1.21.8", "fabric", "neoforge", "forge")
        match("1.21.10", "fabric", "neoforge", "forge")
        match("1.21.11", "fabric", "neoforge", "forge")
        match("26.1.2", "fabric", "neoforge", "forge")
        match("26.2", "fabric", "neoforge", "forge")
        match("26.3", "fabric", "neoforge", "forge")
        match("26.4.1", "fabric", "neoforge", "forge")
        vcsVersion = "26.4.1-fabric"
    }
}
