plugins {
    id("pricesnipe.kotlin-base")
    id("pricesnipe.coverage")
    `java-library`
    `java-test-fixtures`
}

dependencies {
    // libraries only log through the slf4j api; this prints those logs when running their tests
    // (Spring Boot apps already bring logback with them)
    testRuntimeOnly(libs.logback.classic)
}
