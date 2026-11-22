pluginManagement {
    includeBuild("build-logic")
}

dependencyResolutionManagement {
    @Suppress("UnstableApiUsage")
    repositories {
        mavenCentral()
    }
}

rootProject.name = "price-snipe"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")