package nz.pricesnipe.crawler.domain.listing

import java.time.Instant
import nz.pricesnipe.crawler.domain.TestTime.NOW
import nz.pricesnipe.crawler.domain.common.Money
import nz.pricesnipe.crawler.domain.common.WebUrl
import nz.pricesnipe.crawler.domain.job.CrawlJobId
import nz.pricesnipe.crawler.domain.retailer.RetailerId

object ListingObservationFactory {
    fun create(
        retailerId: RetailerId = RetailerId("test-shopify-store"),
        jobId: CrawlJobId = CrawlJobId.random(),
        externalId: String = "40123456789",
        productGroupId: String? = "7012345678",
        url: WebUrl = WebUrl.of("https://shop.example.co.nz/products/laptop-15"),
        title: String = "Laptop 15\"",
        variantName: String? = "16GB / 512GB",
        brand: String? = "Example",
        gtin: Gtin? = null,
        mpn: String? = "LP15-16-512",
        price: Money = Money.nzd("1999.00"),
        originalPrice: Money? = null,
        observedAt: Instant = NOW,
    ): ListingObservation =
        ListingObservation(
            retailerId = retailerId,
            jobId = jobId,
            externalId = externalId,
            productGroupId = productGroupId,
            url = url,
            title = title,
            variantName = variantName,
            brand = brand,
            gtin = gtin,
            mpn = mpn,
            price = price,
            originalPrice = originalPrice,
            observedAt = observedAt,
        )
}
