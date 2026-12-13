plugins {
    id("pricesnipe.kotlin-library")
}

group = "nz.pricesnipe.crawler"

dependencies {
    api(projects.services.crawler.domain)
}
