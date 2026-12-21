package nz.pricesnipe.crawler.domain.job

import nz.pricesnipe.crawler.domain.retailer.RetailerSnapshot

data class SubmittedCrawlJob(
    val id: CrawlJobId,
    val retailer: RetailerSnapshot,
    val scope: CrawlScope,
)
