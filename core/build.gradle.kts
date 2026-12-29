plugins {
    `java-library`
    id("com.gradleup.shadow") version "9.2.2"
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.tomlj:tomlj:1.1.1")

    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.11.4")
}

tasks.test {
    useJUnitPlatform()
}

tasks.shadowJar {
    archiveClassifier.set("shadowed")
    relocate("org.tomlj", "io.github.odieusg.swiftstring.shadow.org.tomlj")
    relocate("org.antlr.v4.runtime", "io.github.odieusg.swiftstring.shadow.org.antlr.v4.runtime")
    exclude("org/checkerframework/**")
}

val generatedSourceDirectory = layout.buildDirectory.dir("generated/sources/modMetadata/java")

sourceSets {
    main {
        java.srcDir(generatedSourceDirectory)
    }
}

val generateModMetadata = tasks.register("generateModMetadata") {
    val modId = providers.gradleProperty("mod_id")
    val modName = providers.gradleProperty("mod_name")

    inputs.property("mod_id", modId)
    inputs.property("mod_name", modName)
    outputs.dir(generatedSourceDirectory)

    doLast {
        val generatedSourceRoot = generatedSourceDirectory.get().asFile
        if (generatedSourceRoot.exists() && !generatedSourceRoot.deleteRecursively()) {
            throw GradleException("Could not clear generated core source directory: $generatedSourceRoot")
        }

        val sourceFile = generatedSourceDirectory.get()
            .file("io/github/odieusg/swiftstring/core/Swiftstring.java")
            .asFile
        sourceFile.parentFile.mkdirs()
        sourceFile.writeText(
            """
            package io.github.odieusg.swiftstring.core;

            public final class Swiftstring {
                public static final String MOD_ID = "${modId.get()}";
                public static final String MOD_NAME = "${modName.get()}";

                private Swiftstring() {
                }

                public static String loadMessage(String loader, String minecraftVersion) {
                    return MOD_NAME + " loaded (" + loader + " for Minecraft " + minecraftVersion + ")";
                }
            }
            """.trimIndent() + "\n"
        )
    }
}

tasks.named<JavaCompile>("compileJava") {
    dependsOn(generateModMetadata)
}
