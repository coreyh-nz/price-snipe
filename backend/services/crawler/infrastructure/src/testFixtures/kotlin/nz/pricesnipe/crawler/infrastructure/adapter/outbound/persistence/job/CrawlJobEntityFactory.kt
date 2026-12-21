package nz.pricesnipe.crawler.infrastructure.adapter.outbound.persistence.job

import java.time.Instant
import java.util.UUID
import nz.pricesnipe.crawler.domain.TestTime.NOW
import nz.pricesnipe.crawler.domain.job.CrawlJobStatus

object CrawlJobEntityFactory {
    fun create(
        id: UUID = UUID.randomUUID(),
        retailer: RetailerSnapshotEmbeddable =
            RetailerSnapshotEmbeddable(
                retailerId = "test-shopify-store",
                baseUrl = "https://shop.example.co.nz",
                discoveryStrategy = "shopify-collection",
                fetchStrategy = "http",
                extractionStrategy = "shopify-json",
            ),
        scopeType: CrawlScopeType = CrawlScopeType.CATEGORY,
        scopeCategoryId: String? = "laptops",
        submittedAt: Instant = NOW,
        status: CrawlJobStatus = CrawlJobStatus.PENDING,
        pendingTasks: Int = 0,
        succeededTasks: Int = 0,
        failedTasks: Int = 0,
        startedAt: Instant? = null,
        finishedAt: Instant? = null,
    ): CrawlJobEntity =
        CrawlJobEntity(
            id = id,
            retailer = retailer,
            scopeType = scopeType,
            scopeCategoryId = scopeCategoryId,
            submittedAt = submittedAt,
            status = status,
            pendingTasks = pendingTasks,
            succeededTasks = succeededTasks,
            failedTasks = failedTasks,
            startedAt = startedAt,
            finishedAt = finishedAt,
        )
}
