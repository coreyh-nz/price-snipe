package nz.pricesnipe.crawler.application.usecase

import java.time.InstantSource
import nz.pricesnipe.crawler.application.port.inbound.SubmitCrawlJob
import nz.pricesnipe.crawler.application.port.outbound.AtomicScope
import nz.pricesnipe.crawler.application.port.outbound.CrawlJobAlreadyExistsException
import nz.pricesnipe.crawler.application.port.outbound.CrawlJobs
import nz.pricesnipe.crawler.domain.job.CrawlJob
import nz.pricesnipe.crawler.domain.job.SubmittedCrawlJob

class SubmitCrawlJobUseCase(
    private val crawlJobs: CrawlJobs,
    private val atomicScope: AtomicScope,
    private val instantSource: InstantSource,
) : SubmitCrawlJob {
    override fun submit(submittedCrawlJob: SubmittedCrawlJob) {
        try {
            atomicScope {
                if (crawlJobs.existsById(submittedCrawlJob.id)) return@atomicScope

                crawlJobs.create(
                    CrawlJob.submit(
                        id = submittedCrawlJob.id,
                        retailer = submittedCrawlJob.retailer,
                        scope = submittedCrawlJob.scope,
                        now = instantSource.instant(),
                    ),
                )
            }
        } catch (_: CrawlJobAlreadyExistsException) {
            // a concurrent submission of the same job won the race, so there is nothing left to do.
        }
    }
}
