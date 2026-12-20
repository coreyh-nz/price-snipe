package nz.pricesnipe.crawler.domain.common

import java.math.BigDecimal
import java.util.Currency

/**
 * A non-negative amount in a currency, normalised to the currency's minor units (NZD 19.9 is stored
 * as 19.90).
 */
class Money
private constructor(
    val amount: BigDecimal,
    val currency: Currency,
) : Comparable<Money> {
    override fun compareTo(other: Money): Int {
        require(currency == other.currency) { "Cannot compare $currency with ${other.currency}" }
        return amount.compareTo(other.amount)
    }

    override fun equals(other: Any?): Boolean =
        other is Money && other.amount == amount && other.currency == currency

    override fun hashCode(): Int = 31 * amount.hashCode() + currency.hashCode()

    override fun toString(): String = "${currency.currencyCode} ${amount.toPlainString()}"

    companion object {
        val NZD: Currency = Currency.getInstance("NZD")

        fun of(
            amount: BigDecimal,
            currency: Currency,
        ): Money {
            require(amount.signum() >= 0) { "Amount must not be negative: $amount" }

            val minorUnits = currency.defaultFractionDigits
            require(amount.stripTrailingZeros().scale() <= minorUnits) {
                "$amount has more decimal places than ${currency.currencyCode} allows ($minorUnits)"
            }

            return Money(amount.setScale(minorUnits), currency)
        }

        fun nzd(amount: String): Money = of(BigDecimal(amount), NZD)
    }
}
