package nz.pricesnipe.crawler.domain.job

import java.time.Instant
import nz.pricesnipe.crawler.domain.common.AggregateRoot
import nz.pricesnipe.crawler.domain.retailer.RetailerSnapshot

/** One crawl requested by the orchestrator. */
class CrawlJob
private constructor(
    override val id: CrawlJobId,
    val retailer: RetailerSnapshot,
    val scope: CrawlScope,
    val submittedAt: Instant,
    status: CrawlJobStatus,
    pendingTasks: Int,
    succeededTasks: Int,
    failedTasks: Int,
    startedAt: Instant?,
    finishedAt: Instant?,
) : AggregateRoot<CrawlJobId, CrawlJobEvent>() {
    var status: CrawlJobStatus = status
        private set

    var pendingTasks: Int = pendingTasks
        private set

    var succeededTasks: Int = succeededTasks
        private set

    var failedTasks: Int = failedTasks
        private set

    var startedAt: Instant? = startedAt
        private set

    var finishedAt: Instant? = finishedAt
        private set

    /** Moves the job to running once discovery has created its first [initialTasks]. */
    fun start(
        initialTasks: Int,
        now: Instant,
    ) {
        check(status == CrawlJobStatus.PENDING) { "Job $id cannot start from $status" }
        require(initialTasks >= 0) { "initialTasks must not be negative" }

        status = CrawlJobStatus.RUNNING
        startedAt = now
        pendingTasks = initialTasks
        record(CrawlJobEvent.Started(id, initialTasks, now))

        if (pendingTasks == 0) finish(now)
    }

    /**
     * Records a task that succeeded and created [followUpTasks] new tasks.
     *
     * Adding the follow-ups and removing the finished task happen in one step, so the pending count
     * can never reach zero while work is still outstanding.
     */
    fun recordTaskSucceeded(
        followUpTasks: Int,
        now: Instant,
    ) {
        require(followUpTasks >= 0) { "followUpTasks must not be negative" }
        checkCanRecordTaskFinished()

        pendingTasks += followUpTasks - 1
        succeededTasks++
        if (pendingTasks == 0) finish(now)
    }

    /** Records a task that failed permanently (retries exhausted or not retryable). */
    fun recordTaskFailed(now: Instant) {
        checkCanRecordTaskFinished()

        pendingTasks--
        failedTasks++
        if (pendingTasks == 0) finish(now)
    }

    private fun checkCanRecordTaskFinished() {
        check(status == CrawlJobStatus.RUNNING) { "Job $id is $status, not running" }
        check(pendingTasks > 0) { "Job $id has no pending tasks" }
    }

    private fun finish(now: Instant) {
        status =
            when {
                failedTasks == 0 -> CrawlJobStatus.COMPLETED
                succeededTasks == 0 -> CrawlJobStatus.FAILED
                else -> CrawlJobStatus.COMPLETED_WITH_ERRORS
            }
        finishedAt = now
        record(CrawlJobEvent.Finished(id, status, succeededTasks, failedTasks, now))
    }

    companion object {
        fun submit(
            id: CrawlJobId,
            retailer: RetailerSnapshot,
            scope: CrawlScope,
            now: Instant,
        ): CrawlJob =
            CrawlJob(
                id = id,
                retailer = retailer,
                scope = scope,
                submittedAt = now,
                status = CrawlJobStatus.PENDING,
                pendingTasks = 0,
                succeededTasks = 0,
                failedTasks = 0,
                startedAt = null,
                finishedAt = null,
            )

        fun rehydrate(
            id: CrawlJobId,
            retailer: RetailerSnapshot,
            scope: CrawlScope,
            submittedAt: Instant,
            status: CrawlJobStatus,
            pendingTasks: Int,
            succeededTasks: Int,
            failedTasks: Int,
            startedAt: Instant?,
            finishedAt: Instant?,
        ): CrawlJob =
            CrawlJob(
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
    }
}
