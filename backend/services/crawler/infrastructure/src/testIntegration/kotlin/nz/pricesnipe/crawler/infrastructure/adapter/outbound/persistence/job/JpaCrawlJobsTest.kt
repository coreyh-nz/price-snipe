package nz.pricesnipe.crawler.infrastructure.adapter.outbound.persistence.job

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.shouldBe
import jakarta.persistence.EntityManager
import nz.pricesnipe.crawler.application.port.outbound.CrawlJobAlreadyExistsException
import nz.pricesnipe.crawler.domain.TestTime.NOW
import nz.pricesnipe.crawler.domain.job.CrawlJobFactory
import nz.pricesnipe.crawler.domain.job.CrawlJobId
import nz.pricesnipe.crawler.domain.job.CrawlJobStatus
import nz.pricesnipe.crawler.domain.job.CrawlScope
import nz.pricesnipe.crawler.domain.job.shouldHaveSameStateAs
import nz.pricesnipe.crawler.infrastructure.support.TestcontainersConfiguration
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.context.annotation.Import

@DataJpaTest
@Import(TestcontainersConfiguration::class, JpaCrawlJobs::class)
class JpaCrawlJobsTest(
    crawlJobs: JpaCrawlJobs,
    repository: JpaCrawlJobsRepository,
    entityManager: EntityManager,
) :
    FunSpec({
        context("create") {
            test("stores every field of the job") {
                // given
                val job = FINISHED_JOB

                // when
                crawlJobs.create(job)
                entityManager.clear()

                // then
                repository.findById(job.id.value).get().toDomain() shouldHaveSameStateAs job
            }

            test("stores a full-catalog job without a category id") {
                // given
                val job = CrawlJobFactory.create(scope = CrawlScope.FullCatalog)

                // when
                crawlJobs.create(job)
                entityManager.clear()

                // then
                repository.findById(job.id.value).get().toDomain().scope shouldBe
                    CrawlScope.FullCatalog
            }

            test("starts the optimistic-locking version at zero") {
                // given
                val job = CrawlJobFactory.create()

                // when
                crawlJobs.create(job)

                // then
                repository.findById(job.id.value).get().version shouldBe 0
            }

            test("refuses to overwrite a job that already exists") {
                // given
                val job = CrawlJobFactory.create()
                crawlJobs.create(job)
                entityManager.clear()

                // when/then
                shouldThrow<CrawlJobAlreadyExistsException> { crawlJobs.create(job) }
            }
        }

        context("existsById") {
            test("finds a job that was created") {
                // given
                val job = CrawlJobFactory.create()
                crawlJobs.create(job)

                // when/then
                crawlJobs.existsById(job.id).shouldBeTrue()
            }

            test("does not find a job that was never created") {
                // when/then
                crawlJobs.existsById(CrawlJobId.random()).shouldBeFalse()
            }
        }
    }) {
    private companion object {
        val FINISHED_JOB =
            CrawlJobFactory.create(
                status = CrawlJobStatus.COMPLETED_WITH_ERRORS,
                succeededTasks = 3,
                failedTasks = 1,
                startedAt = NOW.plusSeconds(60),
                finishedAt = NOW.plusSeconds(600),
            )
    }
}
