package nz.pricesnipe.crawler.domain.retailer

import nz.pricesnipe.crawler.domain.common.WebUrl

@JvmInline
value class RetailerId(
    val value: String,
) {
    init {
        require(value.isNotBlank()) { "RetailerId must not be blank" }
    }
}

/** What the crawler needs to know about a retailer, copied into each job. */
data class RetailerSnapshot(
    val id: RetailerId,
    val baseUrl: WebUrl,
    val strategies: StrategySelection,
)
