package nz.pricesnipe.crawler.domain.job

import java.time.Instant
import nz.pricesnipe.crawler.domain.common.DomainEvent

sealed interface CrawlJobEvent : DomainEvent {
    val jobId: CrawlJobId

    data class Started(
        override val jobId: CrawlJobId,
        val initialTasks: Int,
        override val occurredAt: Instant,
    ) : CrawlJobEvent

    data class Finished(
        override val jobId: CrawlJobId,
        val status: CrawlJobStatus,
        val succeededTasks: Int,
        val failedTasks: Int,
        override val occurredAt: Instant,
    ) : CrawlJobEvent
}
