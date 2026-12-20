package nz.pricesnipe.crawler.domain.job

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withData
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import java.time.Instant
import nz.pricesnipe.crawler.domain.TestTime.NOW
import nz.pricesnipe.crawler.domain.retailer.RetailerSnapshotFactory

class CrawlJobTest :
    FunSpec({
        test("a submitted job is pending with no tasks and no events") {
            // when
            val job = CrawlJob.submit(JOB_ID, RETAILER, CrawlScope.FullCatalog, NOW)

            // then
            job.id shouldBe JOB_ID
            job.retailer shouldBe RETAILER
            job.scope shouldBe CrawlScope.FullCatalog
            job.submittedAt shouldBe NOW
            job.status shouldBe CrawlJobStatus.PENDING
            job.pendingTasks shouldBe 0
            job.startedAt.shouldBeNull()
            job.finishedAt.shouldBeNull()
            job.pullEvents().shouldBeEmpty()
        }

        test("rehydrate restores the stored state without recording events") {
            // when
            val job =
                CrawlJob.rehydrate(
                    id = JOB_ID,
                    retailer = RETAILER,
                    scope = CrawlScope.FullCatalog,
                    submittedAt = NOW,
                    status = CrawlJobStatus.RUNNING,
                    pendingTasks = 4,
                    succeededTasks = 2,
                    failedTasks = 1,
                    startedAt = LATER,
                    finishedAt = null,
                )

            // then
            job.id shouldBe JOB_ID
            job.retailer shouldBe RETAILER
            job.status shouldBe CrawlJobStatus.RUNNING
            job.pendingTasks shouldBe 4
            job.succeededTasks shouldBe 2
            job.failedTasks shouldBe 1
            job.startedAt shouldBe LATER
            job.finishedAt.shouldBeNull()
            job.pullEvents().shouldBeEmpty()
        }

        context("start") {
            test("moves a pending job to running with its initial tasks") {
                // given
                val job = CrawlJobFactory.create()

                // when
                job.start(initialTasks = 3, now = NOW)

                // then
                job.status shouldBe CrawlJobStatus.RUNNING
                job.pendingTasks shouldBe 3
                job.startedAt shouldBe NOW
                job.pullEvents() shouldContainExactly listOf(CrawlJobEvent.Started(job.id, 3, NOW))
            }

            test("completes immediately when discovery found nothing to crawl") {
                // given
                val job = CrawlJobFactory.create()

                // when
                job.start(initialTasks = 0, now = NOW)

                // then
                job.status shouldBe CrawlJobStatus.COMPLETED
                job.pullEvents().last() shouldBe
                    CrawlJobEvent.Finished(job.id, CrawlJobStatus.COMPLETED, 0, 0, NOW)
            }

            test("cannot start twice") {
                // given
                val job = CrawlJobFactory.running()

                // when/then
                shouldThrow<IllegalStateException> { job.start(1, NOW) }
            }

            test("rejects a negative number of initial tasks") {
                // given
                val job = CrawlJobFactory.create()

                // when/then
                shouldThrow<IllegalArgumentException> { job.start(-1, NOW) }
            }
        }

        context("recording finished tasks") {
            test("follow-up tasks keep the job running") {
                // given
                val job = CrawlJobFactory.running(pendingTasks = 1)

                // when
                job.recordTaskSucceeded(followUpTasks = 1, now = NOW)

                // then
                job.status shouldBe CrawlJobStatus.RUNNING
                job.pendingTasks shouldBe 1
                job.succeededTasks shouldBe 1
                job.pullEvents().shouldBeEmpty()
            }

            test("finishes when the last pending task is done") {
                // given
                val job = CrawlJobFactory.running(pendingTasks = 2)

                // when
                job.recordTaskSucceeded(followUpTasks = 0, now = NOW)
                job.recordTaskSucceeded(followUpTasks = 0, now = NOW)

                // then
                job.status shouldBe CrawlJobStatus.COMPLETED
                job.finishedAt shouldBe NOW
                job.pullEvents() shouldContainExactly
                    listOf(CrawlJobEvent.Finished(job.id, CrawlJobStatus.COMPLETED, 2, 0, NOW))
            }

            test("follows a chain of pages until no follow-ups remain") {
                // given
                val job = CrawlJobFactory.running(pendingTasks = 1)

                // when
                repeat(4) { job.recordTaskSucceeded(followUpTasks = 1, now = NOW) }

                // then
                job.status shouldBe CrawlJobStatus.RUNNING

                // when
                job.recordTaskSucceeded(followUpTasks = 0, now = NOW)

                // then
                job.status shouldBe CrawlJobStatus.COMPLETED
                job.succeededTasks shouldBe 5
            }

            data class Case(
                val succeeded: Int,
                val failed: Int,
                val expected: CrawlJobStatus,
            )

            withData(
                nameFn = { "${it.succeeded} succeeded, ${it.failed} failed -> ${it.expected}" },
                Case(3, 0, CrawlJobStatus.COMPLETED),
                Case(2, 1, CrawlJobStatus.COMPLETED_WITH_ERRORS),
                Case(0, 3, CrawlJobStatus.FAILED),
            ) { (succeeded, failed, expected) ->
                // given
                val job = CrawlJobFactory.running(pendingTasks = succeeded + failed)

                // when
                repeat(succeeded) { job.recordTaskSucceeded(0, NOW) }
                repeat(failed) { job.recordTaskFailed(NOW) }

                // then
                job.status shouldBe expected
            }

            test("a failed task finishing the job records a Finished event with the counts") {
                // given
                val job = CrawlJobFactory.running(pendingTasks = 2)

                // when
                job.recordTaskSucceeded(0, NOW)
                job.recordTaskFailed(NOW)

                // then
                job.failedTasks shouldBe 1
                job.finishedAt shouldBe NOW
                job.pullEvents() shouldContainExactly
                    listOf(
                        CrawlJobEvent.Finished(
                            job.id,
                            CrawlJobStatus.COMPLETED_WITH_ERRORS,
                            1,
                            1,
                            NOW,
                        ),
                    )
            }

            test("rejects a negative number of follow-up tasks") {
                // given
                val job = CrawlJobFactory.running()

                // when/then
                shouldThrow<IllegalArgumentException> {
                    job.recordTaskSucceeded(followUpTasks = -1, now = NOW)
                }
            }

            context("rejects task results when the job isn't running with work outstanding") {
                withData(
                    nameFn = { it.first },
                    "pending" to CrawlJobFactory.create(),
                    "finished" to
                        CrawlJobFactory.create(
                            status = CrawlJobStatus.COMPLETED,
                            succeededTasks = 1,
                            finishedAt = NOW,
                        ),
                    // only reachable from inconsistent stored state; the guard stops the count
                    // going negative.
                    "running with nothing pending" to CrawlJobFactory.running(pendingTasks = 0),
                ) { (_, job) ->
                    // when/then
                    shouldThrow<IllegalStateException> { job.recordTaskSucceeded(0, NOW) }
                    shouldThrow<IllegalStateException> { job.recordTaskFailed(NOW) }
                }
            }
        }
    }) {
    private companion object {
        val JOB_ID = CrawlJobId.random()
        val RETAILER = RetailerSnapshotFactory.create()
        val LATER: Instant = NOW.plusSeconds(60)
    }
}
