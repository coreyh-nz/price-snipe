package nz.pricesnipe.crawler.domain.job

import java.time.Instant
import nz.pricesnipe.crawler.domain.TestTime.NOW
import nz.pricesnipe.crawler.domain.retailer.RetailerSnapshot
import nz.pricesnipe.crawler.domain.retailer.RetailerSnapshotFactory

object CrawlJobFactory {
    fun create(
        id: CrawlJobId = CrawlJobId.random(),
        retailer: RetailerSnapshot = RetailerSnapshotFactory.create(),
        scope: CrawlScope = CrawlScope.Category("laptops"),
        submittedAt: Instant = NOW,
        status: CrawlJobStatus = CrawlJobStatus.PENDING,
        pendingTasks: Int = 0,
        succeededTasks: Int = 0,
        failedTasks: Int = 0,
        startedAt: Instant? = null,
        finishedAt: Instant? = null,
    ): CrawlJob =
        CrawlJob.rehydrate(
            id = id,
            retailer = retailer,
            scope = scope,
            submittedAt = submittedAt,
            status = status,
            pendingTasks = pendingTasks,
            succeededTasks = succeededTasks,
            failedTasks = failedTasks,
            startedAt = startedAt,
            finishedAt = finishedAt,
        )

    /** A job that started at [NOW] and has [pendingTasks] outstanding. */
    fun running(pendingTasks: Int = 1): CrawlJob =
        create(status = CrawlJobStatus.RUNNING, pendingTasks = pendingTasks, startedAt = NOW)
}
