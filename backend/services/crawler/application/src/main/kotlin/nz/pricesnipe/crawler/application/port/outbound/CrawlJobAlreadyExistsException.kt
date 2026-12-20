package nz.pricesnipe.crawler.application.port.outbound

import nz.pricesnipe.crawler.domain.job.CrawlJobId

class CrawlJobAlreadyExistsException(
    id: CrawlJobId,
    cause: Throwable? = null,
) : RuntimeException("Crawl job $id already exists", cause)
