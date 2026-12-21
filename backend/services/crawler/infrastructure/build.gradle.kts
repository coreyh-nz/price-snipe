plugins {
    id("pricesnipe.spring-boot-app")
    id("pricesnipe.spring-jpa")
}

group = "nz.pricesnipe.crawler"

dependencies {
    implementation(projects.services.crawler.application)

    testImplementation(testFixtures(projects.services.crawler.domain))
    testFixturesImplementation(testFixtures(projects.services.crawler.domain))
}
