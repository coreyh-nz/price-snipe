package nz.pricesnipe.crawler.domain.common

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import java.math.BigDecimal
import java.util.Currency

class MoneyTest :
    FunSpec({
        test("normalises to the currency's minor units so formatting doesn't affect equality") {
            // when/then
            Money.nzd("19.9") shouldBe Money.nzd("19.90")
            Money.nzd("20") shouldBe Money.nzd("20.00")
            Money.nzd("19.9").amount shouldBe BigDecimal("19.90")
        }

        test("allows trailing zeros beyond the minor units") {
            // when/then
            Money.nzd("19.990") shouldBe Money.nzd("19.99")
        }

        test("rejects more precision than the currency has") {
            // when/then
            shouldThrow<IllegalArgumentException> { Money.nzd("19.999") }
        }

        test("rejects negative amounts") {
            // when/then
            shouldThrow<IllegalArgumentException> { Money.nzd("-1.00") }
        }

        test("compares amounts in the same currency") {
            // when/then
            Money.nzd("100.00") shouldBeGreaterThan Money.nzd("99.99")
        }

        test("refuses to compare different currencies") {
            // when/then
            shouldThrow<IllegalArgumentException> { TEN_NZD.compareTo(TEN_AUD) }
        }

        test("equal amounts in different currencies are not equal") {
            // when/then
            TEN_NZD shouldNotBe TEN_AUD
        }

        test("different amounts are not equal") {
            // when/then
            TEN_NZD shouldNotBe Money.nzd("10.01")
        }

        test("is not equal to a bare amount") {
            // when/then
            TEN_NZD shouldNotBe TEN
        }

        test("equal values have equal hash codes") {
            // when/then
            Money.nzd("19.9").hashCode() shouldBe Money.nzd("19.90").hashCode()
        }

        test("prints the currency code and the plain amount") {
            // when/then
            Money.nzd("1999.9").toString() shouldBe "NZD 1999.90"
        }
    }) {
    private companion object {
        val TEN = BigDecimal("10.00")
        val TEN_NZD = Money.of(TEN, Money.NZD)
        val TEN_AUD = Money.of(TEN, Currency.getInstance("AUD"))
    }
}
