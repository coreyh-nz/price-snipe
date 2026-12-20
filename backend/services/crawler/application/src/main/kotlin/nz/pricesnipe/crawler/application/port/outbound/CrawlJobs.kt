package nz.pricesnipe.crawler.application.port.outbound

import nz.pricesnipe.crawler.domain.job.CrawlJob
import nz.pricesnipe.crawler.domain.job.CrawlJobId

interface CrawlJobs {
    fun existsById(id: CrawlJobId): Boolean

    /** @throws CrawlJobAlreadyExistsException if a job with the same id is already stored. */
    fun create(crawlJob: CrawlJob)
}
