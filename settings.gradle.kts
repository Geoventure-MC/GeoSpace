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

        vcsVersion = "1.20.1-forge"
    }
}

rootProject.name = "GeoSpace"

includeBuild(providers.gradleProperty("geocore.dir").orElse("../_wt-geocore-amont108").get()) {
    dependencySubstitution {
        substitute(module("fr.geoventure:geocore-forge-1.20.1")).using(project(":1.20.1-forge"))
    }
}

includeBuild(providers.gradleProperty("geontm.dir").orElse("../_wt-geontm-amont108").get()) {
    dependencySubstitution {
        substitute(module("fr.geoventure.geontm:geontm-forge-1.20.1")).using(project(":1.20.1-forge"))
    }
}

