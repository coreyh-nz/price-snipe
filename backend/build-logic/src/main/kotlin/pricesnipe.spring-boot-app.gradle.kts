plugins {
    id("pricesnipe.kotlin-base")
    id("pricesnipe.coverage-report")
    id("org.jetbrains.kotlin.plugin.spring")
    id("org.springframework.boot")
    `java-test-fixtures`
    `jvm-test-suite`
}

// - test:            plain unit tests, no Spring context, no Docker
// - testIntegration: tests that start a Spring context or Testcontainers
// helpers shared by both live in testFixtures. `check` runs both suites.
testing {
    suites {
        register<JvmTestSuite>("testIntegration") {
            dependencies {
                implementation(project())
                implementation(testFixtures(project()))
            }
            targets.configureEach {
                testTask.configure { shouldRunAfter(tasks.named("test")) }
            }
        }
    }
}

// integration tests can use everything unit tests can, plus the Spring test dependencies below
configurations.named("testIntegrationImplementation") {
    extendsFrom(configurations.testImplementation.get())
}

configurations.named("testIntegrationRuntimeOnly") {
    extendsFrom(configurations.testRuntimeOnly.get())
}

tasks.named("check") { dependsOn(testing.suites.named("testIntegration")) }

dependencies {
    implementation(platform(libs.spring.boot.bom))
    testImplementation(platform(libs.spring.boot.bom))
    testFixturesImplementation(platform(libs.spring.boot.bom))
    developmentOnly(platform(libs.spring.boot.bom))

    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.spring.boot.starter.actuator)
    implementation(libs.jackson.module.kotlin)
    implementation(libs.kotlin.reflect)

    developmentOnly(libs.spring.boot.devtools)

    "testIntegrationImplementation"(libs.spring.boot.starter.test)
    "testIntegrationImplementation"(libs.kotest.extensions.spring)
    "testIntegrationImplementation"(libs.springmockk)
}
