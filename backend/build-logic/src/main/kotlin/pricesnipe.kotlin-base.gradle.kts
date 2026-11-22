plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jlleitschuh.gradle.ktlint")
}

group = "nz.pricesnipe"

kotlin {
    jvmToolchain(
        libs.versions.java
            .get()
            .toInt(),
    )
    compilerOptions {
        freeCompilerArgs.add("-Xjsr305=strict")
    }
}

ktlint {
    version.set(libs.versions.ktlint.asProvider())
}

dependencies {
    implementation(platform(libs.kotlin.bom))

    testImplementation(libs.kotest.runner.junit5)
    testImplementation(libs.kotest.assertions.core)
    testImplementation(libs.mockk)
    testRuntimeOnly(libs.junit.platform.launcher)
}

pluginManager.withPlugin("java-test-fixtures") {
    dependencies {
        "testFixturesImplementation"(platform(libs.kotlin.bom))
    }
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}
