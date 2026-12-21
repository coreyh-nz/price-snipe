package nz.pricesnipe.crawler.application.usecase

import io.github.oshai.kotlinlogging.KotlinLogging
import java.time.InstantSource
import nz.pricesnipe.crawler.application.port.inbound.SubmitCrawlJob
import nz.pricesnipe.crawler.application.port.outbound.AtomicScope
import nz.pricesnipe.crawler.application.port.outbound.CrawlJobAlreadyExistsException
import nz.pricesnipe.crawler.application.port.outbound.CrawlJobs
import nz.pricesnipe.crawler.domain.job.CrawlJob
import nz.pricesnipe.crawler.domain.job.SubmittedCrawlJob

private val logger = KotlinLogging.logger {}

class SubmitCrawlJobUseCase(
    private val crawlJobs: CrawlJobs,
    private val atomicScope: AtomicScope,
    private val instantSource: InstantSource,
) : SubmitCrawlJob {
    override fun submit(submittedCrawlJob: SubmittedCrawlJob) {
        val id = submittedCrawlJob.id
        logger.debug { "Submitting crawl job $id" }

        val created = trySubmit(submittedCrawlJob)
        if (created) {
            logger.info {
                "Crawl job $id submitted for retailer ${submittedCrawlJob.retailer.id.value} " +
                    "(scope: ${submittedCrawlJob.scope})"
            }
        } else {
            logger.debug { "Crawl job $id already exists, nothing to do" }
        }
    }

    private fun trySubmit(submittedCrawlJob: SubmittedCrawlJob) =
        try {
            atomicScope {
                val id = submittedCrawlJob.id
                if (crawlJobs.existsById(id)) {
                    return@atomicScope false
                }

                crawlJobs.create(
                    CrawlJob.submit(
                        id = id,
                        retailer = submittedCrawlJob.retailer,
                        scope = submittedCrawlJob.scope,
                        now = instantSource.instant(),
                    ),
                )
                true
            }
        } catch (_: CrawlJobAlreadyExistsException) {
            false
        }
}
