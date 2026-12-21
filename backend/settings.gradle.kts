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

include(
    ":services:crawler:domain",
    ":services:crawler:application",
    ":services:crawler:infrastructure",
)

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
