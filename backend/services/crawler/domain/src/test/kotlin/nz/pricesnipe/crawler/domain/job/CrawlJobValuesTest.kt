package nz.pricesnipe.crawler.domain.job

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withData
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import java.util.UUID

class CrawlJobValuesTest :
    FunSpec({
        context("CrawlJobId") {
            test("prints as the bare UUID") {
                // given
                val uuid = UUID.fromString("3f2b8c1e-6d0a-4c3e-9a51-0b7f2d4e6a81")

                // when/then
                CrawlJobId(uuid).toString() shouldBe "3f2b8c1e-6d0a-4c3e-9a51-0b7f2d4e6a81"
            }

            test("random ids are unique") {
                // when/then
                CrawlJobId.random() shouldNotBe CrawlJobId.random()
            }
        }

        context("CrawlScope.Category") {
            test("keeps the retailer's category id") {
                // when/then
                CrawlScope.Category("laptops").externalId shouldBe "laptops"
            }

            withData(nameFn = { "rejects '$it'" }, "", "   ") { blank ->
                // when/then
                shouldThrow<IllegalArgumentException> { CrawlScope.Category(blank) }
            }
        }

        context("CrawlJobStatus") {
            test("only terminal statuses are finished") {
                // when/then
                CrawlJobStatus.entries.filter { it.isFinished } shouldBe
                    listOf(
                        CrawlJobStatus.COMPLETED,
                        CrawlJobStatus.COMPLETED_WITH_ERRORS,
                        CrawlJobStatus.FAILED,
                    )
            }
        }
    })
