plugins {
    java
    id("xyz.jpenilla.run-paper") version "3.2.0"
}

evaluationDependsOn(":core")

val modId = providers.gradleProperty("mod_id").get()
val modName = providers.gradleProperty("mod_name").get()
val pluginName = providers.gradleProperty("plugin_name").get()
val modVersion = providers.gradleProperty("mod_version").get()

version = modVersion
base.archivesName.set("$modId-paper")

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.1-R0.1-SNAPSHOT")
    implementation(project(":core"))
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

// The data pack files (hidden draw enchantments) come from the shared resources; the bootstrapper
// copies them into the world's datapacks folder.
sourceSets {
    main {
        resources.srcDir(rootProject.file("src/main/resources"))
        resources.exclude("fabric.mod.json", "META-INF/**", "swiftstring.mixins.json")
    }
}

tasks.processResources {
    val properties = mapOf(
        "mod_id" to modId,
        "mod_name" to modName,
        "plugin_name" to pluginName,
        "mod_version" to modVersion
    )
    inputs.properties(properties)
    filesMatching("paper-plugin.yml") {
        expand(properties)
    }
}

tasks.named<Jar>("jar") {
    val coreShadowJar = project(":core").tasks.named<Jar>("shadowJar")
    dependsOn(coreShadowJar)
    from(coreShadowJar.map { zipTree(it.archiveFile.get().asFile) })
}

// Test servers, one per Minecraft version the plugin is checked on: runPaper1211, runPaper2641, ...
val paperTestVersions = listOf("1.21.1", "1.21.4", "1.21.8", "1.21.10", "1.21.11", "26.1.2", "26.2", "26.3", "26.4.1")

// One Paper jar covers every tested version: swiftstring-paper-1.0+1.21.1-26.4.1.jar.
tasks.named<Jar>("jar") {
    archiveVersion.set("$modVersion+${paperTestVersions.first()}-${paperTestVersions.last()}")
}

val pluginJar = tasks.named<Jar>("jar").flatMap { it.archiveFile }

// Copies the finished jar into build/release at the root (run ./gradlew release).
tasks.register<Copy>("releaseJar") {
    dependsOn(":cleanRelease")
    from(pluginJar)
    into(rootProject.layout.buildDirectory.dir("release"))
}
for (testVersion in paperTestVersions) {
    tasks.register<xyz.jpenilla.runpaper.task.RunServer>("runPaper" + testVersion.replace(".", "")) {
        minecraftVersion(testVersion)
        runDirectory(rootProject.file("run/paper/$testVersion"))
        pluginJars(pluginJar)
        javaLauncher = javaToolchains.launcherFor {
            languageVersion.set(JavaLanguageVersion.of(if (testVersion.startsWith("1.")) 21 else 25))
        }
    }
}
