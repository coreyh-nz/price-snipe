package nz.pricesnipe.crawler.domain.job

import java.util.UUID

/** The submitter-generated ID of a crawl job to make a submission idempotent. */
@JvmInline
value class CrawlJobId(
    val value: UUID,
) {
    override fun toString(): String = value.toString()

    companion object {
        fun random(): CrawlJobId = CrawlJobId(UUID.randomUUID())
    }
}
