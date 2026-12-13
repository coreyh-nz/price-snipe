plugins {
    id("pricesnipe.spring-boot-app")
}

group = "nz.pricesnipe.crawler"

dependencies {
    implementation(projects.services.crawler.application)
}
