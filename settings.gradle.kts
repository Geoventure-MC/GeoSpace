pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.neoforged.net/releases/") { name = "NeoForged" }
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie" }
        maven("https://maven.kikugie.dev/snapshots") { name = "KikuGie Snapshots" }
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
    id("dev.kikugie.stonecutter") version "0.9.8"
}

stonecutter {
    create(rootProject) {
        fun match(version: String, vararg loaders: String) = loaders.forEach {
            version("$version-$it", version).buildscript = "build.$it.gradle.kts"
        }

        
        match("1.20.1", "forge")
        match("26.3", "neoforge")

        vcsVersion = "26.3-neoforge"
    }
}

rootProject.name = "GeoSpace"

// Branche port-26.3 : GeoCore et GeoNTM des worktrees de portage voisins (D:\dev\port263).
includeBuild(providers.gradleProperty("geocore.dir").orElse("../GeoCore").get()) {
    dependencySubstitution {
        listOf("1.20.1-forge", "26.3-neoforge").forEach { node ->
            val (mc, loader) = node.split('-', limit = 2)
            substitute(module("fr.geoventure:geocore-$loader-$mc")).using(project(":$node"))
        }
    }
}

includeBuild(providers.gradleProperty("geontm.dir").orElse("../GeoNTM").get()) {
    dependencySubstitution {
        listOf("1.20.1-forge", "26.3-neoforge").forEach { node ->
            val (mc, loader) = node.split('-', limit = 2)
            substitute(module("fr.geoventure.geontm:geontm-$loader-$mc")).using(project(":$node"))
        }
    }
}
