plugins {
    id("dev.kikugie.loom-back-compat") version "0.4.3"
}

evaluationDependsOn(":core")

val minecraftVersion = sc.current.version
// Minecraft 1.21.x runs on Java 21; 26.1 and later need Java 25.
val javaVersion = if (minecraftVersion.startsWith("1.")) 21 else 25
// A node can borrow another version's code: src.shared for src/versions/<v>/shared and
// src.fabric for src/versions/<v>/fabric, when the Minecraft code it needs is the same.
fun prop(key: String) = runCatching { sc.properties[key] }.getOrNull()?.toString()
val sharedVersion = prop("src.shared") ?: minecraftVersion
val loaderCodeVersion = prop("src.fabric") ?: minecraftVersion
val mcMin = sc.properties["mc.min"]
val mcMax = sc.properties["mc.max"]
val fabricRunDirectory = rootProject.file("run/fabric/${project.name.removeSuffix("-fabric")}")
val modId = providers.gradleProperty("mod_id").get()
val modName = providers.gradleProperty("mod_name").get()
val modVersion = providers.gradleProperty("mod_version").get()
val fabricLoaderVersion = sc.properties["deps.fabric_loader"]
val fabricApiVersion = sc.properties["deps.fabric_api"]

// Jar names carry the Minecraft range the jar covers, e.g. swiftstring-fabric-1.0+1.21.2-1.21.4.jar.
version = "$modVersion+" + (if (mcMin == mcMax) mcMin else "$mcMin-$mcMax")
base.archivesName.set("$modId-fabric")

sourceSets {
    main {
        // Version-specific code lives in src/versions/<minecraft version>/{shared,fabric}/java.
        java.setSrcDirs(listOf(
            rootProject.file("src/shared/java"),
            rootProject.file("src/fabric/java"),
            rootProject.file("src/versions/$sharedVersion/shared/java"),
            rootProject.file("src/versions/$loaderCodeVersion/fabric/java")
        ))
        java.srcDir(layout.buildDirectory.dir("generated/sources/buildInfo/java"))
        resources.setSrcDirs(listOf(rootProject.file("src/main/resources")))
    }
}

val generatedBuildInfoDirectory = layout.buildDirectory.dir("generated/sources/buildInfo/java")
val generateBuildInfo = tasks.register("generateBuildInfo") {
    outputs.dir(generatedBuildInfoDirectory)

    doLast {
        val sourceFile = generatedBuildInfoDirectory.get()
            .file("io/github/odieusg/swiftstring/BuildInfo.java")
            .asFile
        sourceFile.parentFile.mkdirs()
        sourceFile.writeText(
            """
            package io.github.odieusg.swiftstring;

            public final class BuildInfo {
                public static final String MINECRAFT_VERSION = "$minecraftVersion";

                private BuildInfo() {
                }
            }
            """.trimIndent() + "\n"
        )
    }
}

dependencies {
    minecraft("com.mojang:minecraft:$minecraftVersion")
    loomx.applyMojangMappings()

    modImplementation("net.fabricmc:fabric-loader:$fabricLoaderVersion")
    modImplementation("net.fabricmc.fabric-api:fabric-api:$fabricApiVersion")
    implementation(project(":core"))
}

tasks.named<JavaCompile>("compileJava") {
    dependsOn(generateBuildInfo)
}

tasks.withType<Jar>().configureEach {
    dependsOn(generateBuildInfo)
}

loom {
    runs {
        named("server") {
            runDirectory = fabricRunDirectory
        }
    }
}

java {
    withSourcesJar()
    sourceCompatibility = JavaVersion.toVersion(javaVersion)
    targetCompatibility = JavaVersion.toVersion(javaVersion)
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(javaVersion))
    }
}

tasks.processResources {
    exclude("META-INF/neoforge.mods.toml", "META-INF/mods.toml")

    val properties = mapOf(
        "mod_id" to modId,
        "mod_name" to modName,
        "mod_version" to version.toString(),
        "minecraft_version" to minecraftVersion,
        "mc_min" to mcMin,
        "mc_max" to mcMax,
        "fabric_loader_version" to fabricLoaderVersion,
        "java_version" to javaVersion.toString()
    )
    inputs.properties(properties)
    filesMatching("fabric.mod.json") {
        expand(properties)
    }
}

tasks.named<Jar>("jar") {
    val coreShadowJar = project(":core").tasks.named<Jar>("shadowJar")
    dependsOn(coreShadowJar)
    from(coreShadowJar.map { zipTree(it.archiveFile.get().asFile) })
}

// Copies the finished jar into build/release at the root (run ./gradlew release).
tasks.register<Copy>("releaseJar") {
    dependsOn(":cleanRelease")
    // remapJar makes the finished jar on 1.21.x; 26.x has no remapping, so it's jar.
    from(if ("remapJar" in tasks.names) tasks.named("remapJar") else tasks.named("jar"))
    into(rootProject.layout.buildDirectory.dir("release"))
}
