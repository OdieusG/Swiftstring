plugins {
    id("net.neoforged.moddev") version "2.0.152"
}

evaluationDependsOn(":core")

val minecraftVersion = sc.current.version
// Minecraft 1.21.x runs on Java 21; 26.1 and later need Java 25.
val javaVersion = if (minecraftVersion.startsWith("1.")) 21 else 25
// A node can borrow another version's code: src.shared for src/versions/<v>/shared and
// src.neoforge for src/versions/<v>/neoforge, when the Minecraft code it needs is the same.
fun prop(key: String) = runCatching { sc.properties[key] }.getOrNull()?.toString()
val sharedVersion = prop("src.shared") ?: minecraftVersion
val loaderCodeVersion = prop("src.neoforge") ?: minecraftVersion
val mcMin = sc.properties["mc.min"]
val mcMax = sc.properties["mc.max"]
val modId = providers.gradleProperty("mod_id").get()
val modName = providers.gradleProperty("mod_name").get()
val modVersion = providers.gradleProperty("mod_version").get()
val neoForgeVersion = sc.properties["deps.neo_loader"]

// Jar names carry the Minecraft range the jar covers, e.g. swiftstring-neoforge-1.0+1.21.2-1.21.4.jar.
version = "$modVersion+" + (if (mcMin == mcMax) mcMin else "$mcMin-$mcMax")
base.archivesName.set("$modId-neoforge")

sourceSets {
    main {
        // Version-specific code lives in src/versions/<minecraft version>/{shared,neoforge}/java.
        java.setSrcDirs(listOf(
            rootProject.file("src/shared/java"),
            rootProject.file("src/neoforge/java"),
            rootProject.file("src/versions/$sharedVersion/shared/java"),
            rootProject.file("src/versions/$loaderCodeVersion/neoforge/java")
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
    implementation(project(":core"))
}

tasks.named<JavaCompile>("compileJava") {
    dependsOn(generateBuildInfo)
}

tasks.withType<Jar>().configureEach {
    dependsOn(generateBuildInfo)
}

neoForge {
    version = neoForgeVersion

    mods {
        register(modId) {
            sourceSet(sourceSets.main.get())
        }
    }

    runs {
        register("server") {
            gameDirectory = rootProject.file("run/neoforge/$minecraftVersion")
            server()
        }
    }
}

// NeoForge before 1.21.9 needs core on its extra runtime classpath; later versions removed it.
if (minecraftVersion in setOf("1.21.1", "1.21.4", "1.21.8")) {
    dependencies {
        add("additionalRuntimeClasspath", project(":core"))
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
    exclude("fabric.mod.json", "META-INF/mods.toml")

    val properties = mapOf(
        "mod_id" to modId,
        "mod_name" to modName,
        "mod_version" to version.toString(),
        "minecraft_version" to minecraftVersion,
        // NeoForge rejects a range like [1.21.1,1.21.1]; a single version is written [1.21.1].
        "mc_range" to if (mcMin == mcMax) "[$mcMin]" else "[$mcMin,$mcMax]",
        "neoforge_version" to neoForgeVersion
    )
    inputs.properties(properties)
    filesMatching("META-INF/neoforge.mods.toml") {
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
    from(tasks.named("jar"))
    into(rootProject.layout.buildDirectory.dir("release"))
}
