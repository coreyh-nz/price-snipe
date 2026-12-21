plugins {
    id("org.jetbrains.kotlin.jvm")
    id("com.ncorti.ktfmt.gradle")
}

group = "nz.pricesnipe"

kotlin {
    jvmToolchain(libs.versions.java.get().toInt())
    compilerOptions {
        freeCompilerArgs.add("-Xjsr305=strict")
    }
}

ktfmt {
    kotlinLangStyle()
    maxWidth.set(100)
}

dependencies {
    implementation(platform(libs.kotlin.bom))
    implementation(libs.kotlin.logging)

    testImplementation(libs.kotest.runner.junit5)
    testImplementation(libs.kotest.assertions.core)
    testImplementation(libs.mockk)
    testRuntimeOnly(libs.junit.platform.launcher)
}

pluginManager.withPlugin("java-test-fixtures") {
    dependencies {
        "testFixturesImplementation"(platform(libs.kotlin.bom))
        "testFixturesImplementation"(libs.kotest.assertions.core)
    }
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}
