package nz.pricesnipe.crawler.domain.job

import nz.pricesnipe.crawler.domain.retailer.RetailerSnapshot
import nz.pricesnipe.crawler.domain.retailer.RetailerSnapshotFactory

object SubmittedCrawlJobFactory {
    fun create(
        id: CrawlJobId = CrawlJobId.random(),
        retailer: RetailerSnapshot = RetailerSnapshotFactory.create(),
        scope: CrawlScope = CrawlScope.Category("laptops"),
    ): SubmittedCrawlJob = SubmittedCrawlJob(id, retailer, scope)
}
