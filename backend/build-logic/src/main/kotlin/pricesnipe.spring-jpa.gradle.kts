plugins {
    id("pricesnipe.spring-boot-app")
    id("org.jetbrains.kotlin.plugin.jpa")
}

allOpen {
    annotation("jakarta.persistence.Entity")
    annotation("jakarta.persistence.Embeddable")
    annotation("jakarta.persistence.MappedSuperclass")
}

dependencies {
    implementation(libs.spring.boot.starter.data.jpa)
    implementation(libs.spring.boot.starter.flyway)
    runtimeOnly(libs.flyway.database.postgresql)
    runtimeOnly(libs.postgresql)

    "testIntegrationImplementation"(libs.spring.boot.starter.data.jpa.test)
    "testIntegrationImplementation"(libs.spring.boot.testcontainers)
    "testIntegrationImplementation"(libs.testcontainers.postgresql)
}
