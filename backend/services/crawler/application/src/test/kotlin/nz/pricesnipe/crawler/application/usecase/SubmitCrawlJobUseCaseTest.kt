package nz.pricesnipe.crawler.application.usecase

import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import java.time.InstantSource
import nz.pricesnipe.crawler.application.port.outbound.AtomicScope
import nz.pricesnipe.crawler.application.port.outbound.CrawlJobAlreadyExistsException
import nz.pricesnipe.crawler.application.port.outbound.CrawlJobs
import nz.pricesnipe.crawler.domain.TestTime.NOW
import nz.pricesnipe.crawler.domain.job.CrawlJob
import nz.pricesnipe.crawler.domain.job.CrawlJobStatus
import nz.pricesnipe.crawler.domain.job.SubmittedCrawlJobFactory

class SubmitCrawlJobUseCaseTest :
    FunSpec({
        lateinit var crawlJobs: CrawlJobs
        lateinit var atomicScope: RecordingAtomicScope
        lateinit var useCase: SubmitCrawlJobUseCase

        beforeTest {
            crawlJobs = mockk(relaxUnitFun = true)
            atomicScope = RecordingAtomicScope()
            useCase = SubmitCrawlJobUseCase(crawlJobs, atomicScope, InstantSource.fixed(NOW))
        }

        test("creates a pending job for a new submission, stamped with the current time") {
            // given
            every { crawlJobs.existsById(SUBMISSION.id) } returns false
            val created = slot<CrawlJob>()
            every { crawlJobs.create(capture(created)) } returns Unit

            // when
            useCase.submit(SUBMISSION)

            // then
            with(created.captured) {
                id shouldBe SUBMISSION.id
                retailer shouldBe SUBMISSION.retailer
                scope shouldBe SUBMISSION.scope
                submittedAt shouldBe NOW
                status shouldBe CrawlJobStatus.PENDING
                startedAt.shouldBeNull()
            }
        }

        test("ignores a resubmission of a job that already exists") {
            // given
            every { crawlJobs.existsById(SUBMISSION.id) } returns true

            // when
            useCase.submit(SUBMISSION)

            // then
            verify(exactly = 0) { crawlJobs.create(any()) }
        }

        test("ignores a submission that loses the race to create the same job") {
            // given
            every { crawlJobs.existsById(SUBMISSION.id) } returns false
            every { crawlJobs.create(any()) } throws CrawlJobAlreadyExistsException(SUBMISSION.id)

            // when/then
            shouldNotThrowAny { useCase.submit(SUBMISSION) }
        }

        test("checks for and creates the job inside one atomic scope") {
            // given
            every { crawlJobs.existsById(SUBMISSION.id) } answers
                {
                    atomicScope.log += "existsById (in scope: ${atomicScope.active})"
                    false
                }
            every { crawlJobs.create(any()) } answers
                {
                    atomicScope.log += "create (in scope: ${atomicScope.active})"
                }

            // when
            useCase.submit(SUBMISSION)

            // then
            atomicScope.log shouldContainExactly
                listOf(
                    "begin",
                    "existsById (in scope: true)",
                    "create (in scope: true)",
                    "end",
                )
        }
    }) {
    private companion object {
        val SUBMISSION = SubmittedCrawlJobFactory.create()
    }
}

/** Runs blocks directly, logging when a scope opens and closes so tests can see what ran in it. */
private class RecordingAtomicScope : AtomicScope {
    val log = mutableListOf<String>()
    var active = false
        private set

    override fun <T> invoke(block: () -> T): T {
        log += "begin"
        active = true
        try {
            return block()
        } finally {
            active = false
            log += "end"
        }
    }
}
