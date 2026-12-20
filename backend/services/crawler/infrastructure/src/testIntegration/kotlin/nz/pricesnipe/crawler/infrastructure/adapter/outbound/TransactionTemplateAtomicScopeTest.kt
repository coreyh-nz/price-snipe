package nz.pricesnipe.crawler.infrastructure.adapter.outbound

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.shouldBe
import nz.pricesnipe.crawler.application.port.outbound.CrawlJobs
import nz.pricesnipe.crawler.domain.job.CrawlJobFactory
import nz.pricesnipe.crawler.infrastructure.adapter.outbound.persistence.job.JpaCrawlJobsRepository
import nz.pricesnipe.crawler.infrastructure.support.TestcontainersConfiguration
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import

/** Not wrapped in a test transaction, so commits and rollbacks actually happen. */
@SpringBootTest
@Import(TestcontainersConfiguration::class)
@Suppress("BlockingMethodInNonBlockingContext")
class TransactionTemplateAtomicScopeTest(
    atomicScope: TransactionTemplateAtomicScope,
    crawlJobs: CrawlJobs,
    repository: JpaCrawlJobsRepository,
) :
    FunSpec({
        afterTest { repository.deleteAll() }

        test("commits the block's work when it completes") {
            // given
            val job = CrawlJobFactory.create()

            // when
            atomicScope { crawlJobs.create(job) }

            // then
            crawlJobs.existsById(job.id).shouldBeTrue()
        }

        test("rolls back all of the block's work when it throws") {
            // given
            val first = CrawlJobFactory.create()
            val second = CrawlJobFactory.create()

            // when
            val thrown =
                shouldThrow<IllegalStateException> {
                    atomicScope {
                        crawlJobs.create(first)
                        crawlJobs.create(second)
                        error("boom")
                    }
                }

            // then
            thrown.message shouldBe "boom"
            crawlJobs.existsById(first.id).shouldBeFalse()
            crawlJobs.existsById(second.id).shouldBeFalse()
        }

        test("returns the block's result") {
            // when
            val result = atomicScope { "result" }

            // then
            result shouldBe "result"
        }
    })
