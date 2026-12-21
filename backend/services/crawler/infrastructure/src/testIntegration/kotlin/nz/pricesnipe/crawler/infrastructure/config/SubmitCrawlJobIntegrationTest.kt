package nz.pricesnipe.crawler.infrastructure.config

import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.util.concurrent.Callable
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.Executors
import nz.pricesnipe.crawler.application.port.inbound.SubmitCrawlJob
import nz.pricesnipe.crawler.domain.job.CrawlJobStatus
import nz.pricesnipe.crawler.domain.job.CrawlScope
import nz.pricesnipe.crawler.domain.job.SubmittedCrawlJobFactory
import nz.pricesnipe.crawler.infrastructure.adapter.outbound.persistence.job.JpaCrawlJobsRepository
import nz.pricesnipe.crawler.infrastructure.adapter.outbound.persistence.job.toDomain
import nz.pricesnipe.crawler.infrastructure.support.TestcontainersConfiguration
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import

@SpringBootTest
@Import(TestcontainersConfiguration::class)
@Suppress("BlockingMethodInNonBlockingContext")
class SubmitCrawlJobIntegrationTest(
    submitCrawlJob: SubmitCrawlJob,
    repository: JpaCrawlJobsRepository,
) :
    FunSpec({
        afterTest { repository.deleteAll() }

        test("stores a submitted job as pending") {
            // given
            val submission = SubmittedCrawlJobFactory.create()

            // when
            submitCrawlJob.submit(submission)

            // then
            val stored = repository.findById(submission.id.value).get().toDomain()
            stored.status shouldBe CrawlJobStatus.PENDING
            stored.retailer shouldBe submission.retailer
            stored.scope shouldBe submission.scope
        }

        test("keeps the original job when the same id is submitted again") {
            // given
            val original = SubmittedCrawlJobFactory.create(scope = CrawlScope.Category("laptops"))
            val resubmission = original.copy(scope = CrawlScope.FullCatalog)
            submitCrawlJob.submit(original)

            // when
            submitCrawlJob.submit(resubmission)

            // then
            repository.count() shouldBe 1
            repository.findById(original.id.value).get().toDomain().scope shouldBe original.scope
        }

        test("stores one job when the same submission arrives many times at once") {
            // given
            val submission = SubmittedCrawlJobFactory.create()
            val allReady = CyclicBarrier(CONCURRENT_SUBMISSIONS)
            val submit = Callable {
                allReady.await()
                submitCrawlJob.submit(submission)
            }

            // when
            val results =
                Executors.newFixedThreadPool(CONCURRENT_SUBMISSIONS).use { executor ->
                    executor.invokeAll(List(CONCURRENT_SUBMISSIONS) { submit })
                }

            // then
            shouldNotThrowAny { results.forEach { it.get() } }
            repository.count() shouldBe 1
        }
    }) {
    private companion object {
        const val CONCURRENT_SUBMISSIONS = 8
    }
}
