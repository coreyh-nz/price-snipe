package nz.pricesnipe.crawler.domain.job

/** What part of a retailer's site a job covers. */
sealed interface CrawlScope {
    data class Category(
        val externalId: String,
    ) : CrawlScope {
        init {
            require(externalId.isNotBlank()) { "Category id must not be blank" }
        }
    }

    data object FullCatalog : CrawlScope
}
