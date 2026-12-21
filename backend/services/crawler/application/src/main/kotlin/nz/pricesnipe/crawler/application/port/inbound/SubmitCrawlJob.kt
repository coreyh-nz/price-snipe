package nz.pricesnipe.crawler.application.port.inbound

import nz.pricesnipe.crawler.domain.job.SubmittedCrawlJob

interface SubmitCrawlJob {
    fun submit(submittedCrawlJob: SubmittedCrawlJob)
}
