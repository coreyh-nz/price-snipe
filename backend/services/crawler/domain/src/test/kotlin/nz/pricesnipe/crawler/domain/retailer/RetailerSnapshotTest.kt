package nz.pricesnipe.crawler.domain.retailer

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withData
import io.kotest.matchers.shouldBe

class RetailerSnapshotTest :
    FunSpec({
        context("RetailerId") {
            test("keeps its value") {
                // when/then
                RetailerId("noel-leeming").value shouldBe "noel-leeming"
            }

            withData(nameFn = { "rejects '$it'" }, "", "  ") { blank ->
                // when/then
                shouldThrow<IllegalArgumentException> { RetailerId(blank) }
            }
        }

        context("StrategyKey") {
            withData("http", "shopify-json", "gtin13-lookup") { key ->
                // when/then
                StrategyKey(key).value shouldBe key
            }

            context("rejects keys that aren't lowercase kebab-case") {
                withData(
                    nameFn = { "'$it'" },
                    "",
                    "Shopify",
                    "shopify_json",
                    "-http",
                    "http-",
                    "shopify--json",
                ) { key ->
                    // when/then
                    shouldThrow<IllegalArgumentException> { StrategyKey(key) }
                }
            }
        }
    })
