package nz.pricesnipe.crawler.domain.listing

/**
 * A barcode number (GTIN-8, UPC/GTIN-12, EAN/GTIN-13 or GTIN-14) with a valid check digit. The main
 * key for matching the same product across retailers, so every form is zero-padded to 14 digits: a
 * UPC and its EAN-13 form are equal.
 */
@JvmInline
value class Gtin
private constructor(
    val value: String,
) {
    companion object {
        private val VALID_LENGTHS = setOf(8, 12, 13, 14)

        fun of(raw: String): Gtin =
            ofOrNull(raw) ?: throw IllegalArgumentException("Invalid GTIN: '$raw'")

        fun ofOrNull(raw: String?): Gtin? {
            if (raw == null) return null
            val digits = raw.trim()
            if (digits.length !in VALID_LENGTHS || !digits.all { it in '0'..'9' }) return null
            return if (hasValidCheckDigit(digits)) Gtin(digits.padStart(14, '0')) else null
        }

        // GS1 mod-10: from the right (excluding the check digit), weights alternate 3, 1, 3, ...
        private fun hasValidCheckDigit(digits: String): Boolean {
            val sum =
                digits
                    .dropLast(1)
                    .reversed()
                    .mapIndexed { index, char -> char.digitToInt() * if (index % 2 == 0) 3 else 1 }
                    .sum()
            return (10 - sum % 10) % 10 == digits.last().digitToInt()
        }
    }
}
