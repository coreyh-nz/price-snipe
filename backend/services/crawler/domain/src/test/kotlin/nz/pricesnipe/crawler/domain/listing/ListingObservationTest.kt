package nz.pricesnipe.crawler.domain.listing

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import java.math.BigDecimal
import java.util.Currency
import nz.pricesnipe.crawler.domain.common.Money

class ListingObservationTest :
    FunSpec({
        test("is on sale when the original price is higher") {
            // given
            val observation =
                ListingObservationFactory.create(price = SALE_PRICE, originalPrice = FULL_PRICE)

            // when/then
            observation.isOnSale.shouldBeTrue()
        }

        test("is not on sale when the original price equals the price") {
            // given
            val observation =
                ListingObservationFactory.create(price = FULL_PRICE, originalPrice = FULL_PRICE)

            // when/then
            observation.isOnSale.shouldBeFalse()
        }

        test("is not on sale without an original price") {
            // given
            val observation = ListingObservationFactory.create(originalPrice = null)

            // when/then
            observation.isOnSale.shouldBeFalse()
        }

        test("rejects an original price in a different currency") {
            // given
            val aud = Money.of(BigDecimal("2000.00"), Currency.getInstance("AUD"))

            // when/then
            shouldThrow<IllegalArgumentException> {
                ListingObservationFactory.create(originalPrice = aud)
            }
        }

        test("rejects a blank title") {
            // when/then
            shouldThrow<IllegalArgumentException> { ListingObservationFactory.create(title = " ") }
        }

        test("rejects a blank external id") {
            // when/then
            shouldThrow<IllegalArgumentException> {
                ListingObservationFactory.create(externalId = " ")
            }
        }
    }) {
    private companion object {
        val FULL_PRICE = Money.nzd("1999.00")
        val SALE_PRICE = Money.nzd("1799.00")
    }
}
