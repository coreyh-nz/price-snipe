package nz.pricesnipe.crawler.infrastructure.adapter.outbound.persistence.job

import io.kotest.assertions.assertSoftly
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withData
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import java.time.Instant
import nz.pricesnipe.crawler.domain.TestTime.NOW
import nz.pricesnipe.crawler.domain.job.CrawlJobFactory
import nz.pricesnipe.crawler.domain.job.CrawlJobStatus
import nz.pricesnipe.crawler.domain.job.CrawlScope
import nz.pricesnipe.crawler.domain.job.shouldHaveSameStateAs

class CrawlJobMapperTest :
    FunSpec({
        context("toEntity") {
            test("copies every field of the job onto a new, unversioned entity") {
                // given
                val job = FINISHED_JOB

                // when
                val entity = job.toEntity()

                // then
                assertSoftly(entity) {
                    id shouldBe job.id.value
                    retailer.retailerId shouldBe "test-shopify-store"
                    retailer.baseUrl shouldBe "https://shop.example.co.nz"
                    retailer.discoveryStrategy shouldBe "shopify-collection"
                    retailer.fetchStrategy shouldBe "http"
                    retailer.extractionStrategy shouldBe "shopify-json"
                    submittedAt shouldBe NOW
                    status shouldBe CrawlJobStatus.COMPLETED_WITH_ERRORS
                    pendingTasks shouldBe 0
                    succeededTasks shouldBe 3
                    failedTasks shouldBe 1
                    startedAt shouldBe STARTED_AT
                    finishedAt shouldBe FINISHED_AT
                    version.shouldBeNull()
                }
            }

            context("stores the scope as a type plus an optional category id") {
                data class Case(
                    val scope: CrawlScope,
                    val type: CrawlScopeType,
                    val categoryId: String?,
                )

                withData(
                    nameFn = { "${it.scope}" },
                    Case(CrawlScope.Category("laptops"), CrawlScopeType.CATEGORY, "laptops"),
                    Case(CrawlScope.FullCatalog, CrawlScopeType.FULL_CATALOG, null),
                ) { (scope, type, categoryId) ->
                    // when
                    val entity = CrawlJobFactory.create(scope = scope).toEntity()

                    // then
                    entity.scopeType shouldBe type
                    entity.scopeCategoryId shouldBe categoryId
                }
            }
        }

        context("toDomain") {
            context("restores the job that was stored") {
                withData(
                    nameFn = { it.first },
                    "a pending category job" to
                        CrawlJobFactory.create(scope = CrawlScope.Category("laptops")),
                    "a pending full-catalog job" to
                        CrawlJobFactory.create(scope = CrawlScope.FullCatalog),
                    "a finished job" to FINISHED_JOB,
                ) { (_, job) ->
                    // when
                    val restored = job.toEntity().toDomain()

                    // then
                    restored shouldHaveSameStateAs job
                }
            }

            test("rejects a category scope with no category id") {
                // given
                val entity =
                    CrawlJobEntityFactory.create(
                        scopeType = CrawlScopeType.CATEGORY,
                        scopeCategoryId = null,
                    )

                // when/then
                shouldThrow<IllegalStateException> { entity.toDomain() }
            }
        }

        context("copyState") {
            test("copies the job's progress onto its entity, leaving the rest untouched") {
                // given
                val job = CrawlJobFactory.create()
                val entity = job.toEntity()
                job.start(initialTasks = 2, now = STARTED_AT)
                job.recordTaskSucceeded(followUpTasks = 0, now = STARTED_AT)
                job.recordTaskFailed(now = FINISHED_AT)

                // when
                job.copyState(entity)

                // then
                entity.toDomain() shouldHaveSameStateAs job
            }

            test("rejects an entity that belongs to another job") {
                // given
                val otherJobsEntity = CrawlJobFactory.create().toEntity()

                // when/then
                shouldThrow<IllegalArgumentException> {
                    CrawlJobFactory.create().copyState(otherJobsEntity)
                }
            }
        }
    }) {
    private companion object {
        val STARTED_AT: Instant = NOW.plusSeconds(60)
        val FINISHED_AT: Instant = NOW.plusSeconds(600)
        val FINISHED_JOB =
            CrawlJobFactory.create(
                status = CrawlJobStatus.COMPLETED_WITH_ERRORS,
                succeededTasks = 3,
                failedTasks = 1,
                startedAt = STARTED_AT,
                finishedAt = FINISHED_AT,
            )
    }
}
