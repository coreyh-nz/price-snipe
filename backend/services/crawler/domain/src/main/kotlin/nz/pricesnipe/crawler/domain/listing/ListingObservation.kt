package nz.pricesnipe.crawler.domain.listing

import java.time.Instant
import nz.pricesnipe.crawler.domain.common.Money
import nz.pricesnipe.crawler.domain.common.WebUrl
import nz.pricesnipe.crawler.domain.job.CrawlJobId
import nz.pricesnipe.crawler.domain.retailer.RetailerId

/** What one retailer said about one purchasable item at one moment. */
data class ListingObservation(
    val retailerId: RetailerId,
    val jobId: CrawlJobId,
    /** The retailer's own id for this purchasable item. */
    val externalId: String,
    val productGroupId: String?,
    val url: WebUrl,
    val title: String,
    val variantName: String?,
    val brand: String?,
    val gtin: Gtin?,
    val mpn: String?,
    val price: Money,
    /** The "was" price, when the retailer shows one. */
    val originalPrice: Money?,
    val observedAt: Instant,
) {
    init {
        require(externalId.isNotBlank()) { "externalId must not be blank" }
        require(title.isNotBlank()) { "title must not be blank" }
        require(originalPrice == null || originalPrice.currency == price.currency) {
            "originalPrice ($originalPrice) and price ($price) must be in the same currency"
        }
    }

    /**
     * Retailers often send a "was" price equal to the current one, so only a higher one counts as a
     * sale.
     */
    val isOnSale: Boolean
        get() = originalPrice != null && originalPrice > price
}
