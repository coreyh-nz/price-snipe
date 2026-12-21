package nz.pricesnipe.crawler.infrastructure.adapter.outbound.persistence.job

import nz.pricesnipe.crawler.domain.common.WebUrl
import nz.pricesnipe.crawler.domain.job.CrawlJob
import nz.pricesnipe.crawler.domain.job.CrawlJobId
import nz.pricesnipe.crawler.domain.job.CrawlScope
import nz.pricesnipe.crawler.domain.retailer.RetailerId
import nz.pricesnipe.crawler.domain.retailer.RetailerSnapshot
import nz.pricesnipe.crawler.domain.retailer.StrategyKey
import nz.pricesnipe.crawler.domain.retailer.StrategySelection

/** A new entity for a job that has never been saved. */
fun CrawlJob.toEntity(): CrawlJobEntity =
    CrawlJobEntity(
        id = id.value,
        retailer = retailer.toEmbeddable(),
        scopeType = scope.type(),
        scopeCategoryId = (scope as? CrawlScope.Category)?.externalId,
        submittedAt = submittedAt,
        status = status,
        pendingTasks = pendingTasks,
        succeededTasks = succeededTasks,
        failedTasks = failedTasks,
        startedAt = startedAt,
        finishedAt = finishedAt,
    )

/** Copies the job's mutable state onto an entity already loaded in this transaction. */
fun CrawlJob.copyState(entity: CrawlJobEntity) {
    require(entity.id == id.value) {
        "Entity ${entity.id} does not belong to job $id"
    }

    entity.status = status
    entity.pendingTasks = pendingTasks
    entity.succeededTasks = succeededTasks
    entity.failedTasks = failedTasks
    entity.startedAt = startedAt
    entity.finishedAt = finishedAt
}

fun CrawlJobEntity.toDomain(): CrawlJob =
    CrawlJob.rehydrate(
        id = CrawlJobId(id),
        retailer = retailer.toDomain(),
        scope = scope(),
        submittedAt = submittedAt,
        status = status,
        pendingTasks = pendingTasks,
        succeededTasks = succeededTasks,
        failedTasks = failedTasks,
        startedAt = startedAt,
        finishedAt = finishedAt,
    )

private fun CrawlScope.type(): CrawlScopeType =
    when (this) {
        is CrawlScope.Category -> CrawlScopeType.CATEGORY
        CrawlScope.FullCatalog -> CrawlScopeType.FULL_CATALOG
    }

private fun CrawlJobEntity.scope(): CrawlScope =
    when (scopeType) {
        CrawlScopeType.CATEGORY -> {
            CrawlScope.Category(
                checkNotNull(scopeCategoryId) {
                    "Crawl job $id has CATEGORY scope but no category id"
                },
            )
        }

        CrawlScopeType.FULL_CATALOG -> {
            CrawlScope.FullCatalog
        }
    }

private fun RetailerSnapshot.toEmbeddable() =
    RetailerSnapshotEmbeddable(
        retailerId = id.value,
        baseUrl = baseUrl.toString(),
        discoveryStrategy = strategies.discovery.value,
        fetchStrategy = strategies.fetch.value,
        extractionStrategy = strategies.extraction.value,
    )

private fun RetailerSnapshotEmbeddable.toDomain() =
    RetailerSnapshot(
        id = RetailerId(retailerId),
        baseUrl = WebUrl.of(baseUrl),
        strategies =
            StrategySelection(
                discovery = StrategyKey(discoveryStrategy),
                fetch = StrategyKey(fetchStrategy),
                extraction = StrategyKey(extractionStrategy),
            ),
    )
