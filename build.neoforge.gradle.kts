plugins {
    id("java-library")
    id("net.neoforged.moddev") version "2.0.150"
}

fun prop(name: String): String = property(name) as String
fun propOrNull(name: String): String? = (findProperty(name) as String?)?.takeIf { it.isNotBlank() }

val mcVersion = stonecutter.current.version
val javaVersion = prop("java_version").toInt()
val modId = prop("mod.id")
val geoCoreDir = propOrNull("geocore.dir") ?: "../GeoCore"

group = prop("mod.group")
version = "${prop("mod.version")}+$mcVersion"
base.archivesName = "$modId-neoforge"

java { toolchain.languageVersion = JavaLanguageVersion.of(javaVersion) }

// 26.3 : données au format 26.3 que Dejson ne produit pas (features écrites à la main).
sourceSets["main"].resources.srcDir(rootProject.file("src/main/resources-26.3"))

sourceSets["main"].java {
    exclude("fr/geoventure/geospace/platform/fabric/**", "fr/geoventure/geospace/platform/forge/**")
}

// The dev-only probe addon (src/probe), as on the Forge node.
val probe = sourceSets.create("probe") {
    java.exclude("fr/geoventure/geospace/probe/platform/fabric/**", "fr/geoventure/geospace/probe/platform/forge/**")
    compileClasspath += sourceSets["main"].output + sourceSets["main"].compileClasspath
    runtimeClasspath += sourceSets["main"].output + sourceSets["main"].runtimeClasspath
}

val importedTests = sourceSets.findByName("upstreamTests")
val devRunSource = importedTests ?: probe
val neoforgeVersion = prop("deps.neoforge")
val neoforgeFloor = propOrNull("deps.neoforge_floor") ?: neoforgeVersion

neoForge {
    version = neoforgeVersion
    runs {
        configureEach {
            systemProperty("neoforge.enabledGameTestNamespaces", if (importedTests == null) "$modId,geoprobe" else modId)
            ideName = "GeoSpace NeoForge ${name.replaceFirstChar { it.uppercase() }} ($mcVersion)"
            sourceSet = devRunSource
        }
        register("client") {
            client()
            gameDirectory = file("runs/client")
            providers.gradleProperty("quickPlayWorld").orNull?.let { programArguments.addAll("--quickPlaySingleplayer", it) }
        }
        register("gameTestServer") {
            type = "gameTestServer"
            gameDirectory = file("runs/gametest")
            systemProperty("geocore.gametest.datapackDimensions", "true")
            systemProperty("geoprobe.doubleSubstitution", providers.gradleProperty("probe.doubleSubstitution").orElse("false").get())
            systemProperty("geocore.gametest.filter", providers.gradleProperty("gametest.filter").orElse("(geospace|geoprobe):.*").get())
        }
        register("server") {
            server()
            gameDirectory = file("runs/server")
        }
    }
    mods {
        register(modId) {
            sourceSet(sourceSets["main"])
            if (importedTests != null) sourceSet(importedTests)
        }
        if (importedTests == null) register("geoprobe") { sourceSet(probe) }
    }
}

repositories {
    mavenCentral()
    maven("https://maven.blamejared.com") { name = "BlameJared" }
}

dependencies {
    implementation("fr.geoventure:geocore-neoforge-$mcVersion:${prop("deps.geocore")}+$mcVersion")
    implementation("fr.geoventure.geontm:geontm-neoforge-$mcVersion:${prop("deps.geontm")}+$mcVersion")

    val jei = propOrNull("deps.jei_mc")
    val jeiVer = propOrNull("deps.jei")
    if (jei != null && jeiVer != null) {
        compileOnly("mezz.jei:jei-$jei-common-api:$jeiVer")
        compileOnly("mezz.jei:jei-$jei-neoforge-api:$jeiVer")
        runtimeOnly("mezz.jei:jei-$jei-neoforge:$jeiVer")
    }
    compileOnly("org.jspecify:jspecify:1.0.0")
}

val modProps = mapOf(
    "mod_id" to modId,
    "mod_name" to prop("mod.name"),
    "mod_version" to prop("mod.version"),
    "mod_author" to prop("mod.author"),
    "mod_license" to prop("mod.license"),
    "mod_credits" to prop("mod.credits"),
    "mod_description" to prop("mod.description"),
    "minecraft_range" to prop("deps.minecraft_range"),
    "geocore_version" to prop("deps.geocore"),
    "geontm_version" to prop("deps.geontm"),
    "neoforge_version" to neoforgeFloor,
    "neoforge_loader_range" to prop("deps.neoforge_loader_range"),
    "java_version" to javaVersion.toString(),
    "pack_format" to prop("pack_format"),
    "pack_format_entry" to "\"min_format\": ${prop("pack_format")}, \"max_format\": ${prop("pack_format")}",
)

tasks.processResources {
    inputs.properties(modProps)
    filesMatching(listOf("META-INF/neoforge.mods.toml", "pack.mcmeta")) { expand(modProps) }
    exclude("fabric.mod.json", "data/$modId/forge/**", "META-INF/mods.toml")
    // 26.3 n'a plus de registre configured_feature : Dejson et src/main/resources-26.3 écrivent worldgen/feature.
    exclude("data/*/worldgen/configured_feature/**")
    // 26.3 compiles every shader to SPIR-V: its copies (explicit locations, #include) replace the shared ones.
    if (stonecutter.eval(mcVersion, ">=26.3")) {
        val shaders263 = rootProject.file("src/shaders-26.3")
        exclude { !it.file.toPath().startsWith(shaders263.toPath()) && File(shaders263, it.relativePath.pathString).isFile }
        from(shaders263)
    }
}
tasks.named<ProcessResources>("processProbeResources") {
    inputs.properties(modProps)
    filesMatching(listOf("META-INF/neoforge.mods.toml", "pack.mcmeta")) { expand(modProps) }
    exclude("fabric.mod.json", "META-INF/mods.toml")
}

tasks.jar {
    from(files(rootProject.file("LICENSE"), rootProject.file("LICENSE.LESSER"), rootProject.file("CREDITS.txt"))) { rename { "${it}_${prop("mod.id")}" } }
}

tasks.named("createMinecraftArtifacts") { dependsOn(tasks.named("stonecutterGenerate")) }
tasks.compileJava {
    dependsOn(tasks.named("stonecutterGenerate"))
    options.isFork = true
    options.forkOptions.memoryMaximumSize = "6g"
    options.compilerArgs.addAll(listOf("-Xmaxerrs", "10000"))
}
tasks.named<JavaCompile>("compileProbeJava") { dependsOn(tasks.named("stonecutterGenerate")) }
tasks.processResources { dependsOn(tasks.named("stonecutterGenerate")) }

tasks.matching { it.name == "runGameTestServer" }.configureEach {
    doFirst { delete(layout.projectDirectory.dir("runs/gametest/world")) }
}

extra["mc_version"] = mcVersion
extra["java_version"] = javaVersion.toString()
extra["loader_cooking_result_count"] = true
apply(from = rootProject.file("$geoCoreDir/gradle/mod/run-toolchain.gradle.kts"))
apply(from = rootProject.file("$geoCoreDir/gradle/mod/harness-spec.gradle.kts"))
apply(from = rootProject.file("$geoCoreDir/gradle/mod/legacy-recipes.gradle.kts"))
extra["loader"] = "neoforge"
apply(from = rootProject.file("$geoCoreDir/gradle/mod/kubejs-order.gradle.kts"))
apply(from = rootProject.file("$geoCoreDir/gradle/mod/recipe-conditions.gradle.kts"))
// 26.3 : butins, progrès et conditions mod_loaded réécrits au format 26.3.
apply(from = rootProject.file("$geoCoreDir/gradle/mod/data-26.3.gradle.kts"))
apply(from = rootProject.file("$geoCoreDir/gradle/mod/legacy-biomes.gradle.kts"))
apply(from = rootProject.file("$geoCoreDir/gradle/mod/legacy-dimensions.gradle.kts"))
apply(from = rootProject.file("$geoCoreDir/gradle/mod/legacy-assets.gradle.kts"))
apply(from = rootProject.file("$geoCoreDir/gradle/mod/dejson.gradle.kts"))
apply(from = rootProject.file("$geoCoreDir/gradle/mod/generated-data.gradle.kts"))
apply(from = rootProject.file("$geoCoreDir/gradle/mod/mixin-validation.gradle.kts"))
apply(from = rootProject.file("$geoCoreDir/gradle/mod/release-jar.gradle.kts"))
apply(from = rootProject.file("$geoCoreDir/gradle/mod/mod-metadata.gradle.kts"))
