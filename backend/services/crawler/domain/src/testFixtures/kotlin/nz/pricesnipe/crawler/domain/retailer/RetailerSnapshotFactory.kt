package nz.pricesnipe.crawler.domain.retailer

import nz.pricesnipe.crawler.domain.common.WebUrl

object RetailerSnapshotFactory {
    fun create(
        id: RetailerId = RetailerId("test-shopify-store"),
        baseUrl: WebUrl = WebUrl.of("https://shop.example.co.nz"),
        strategies: StrategySelection =
            StrategySelection(
                discovery = StrategyKey("shopify-collection"),
                fetch = StrategyKey("http"),
                extraction = StrategyKey("shopify-json"),
            ),
    ): RetailerSnapshot = RetailerSnapshot(id, baseUrl, strategies)
}
