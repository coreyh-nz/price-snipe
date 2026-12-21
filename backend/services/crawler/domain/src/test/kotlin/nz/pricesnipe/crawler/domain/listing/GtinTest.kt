package nz.pricesnipe.crawler.domain.listing

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withData
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe

class GtinTest :
    FunSpec({
        context("accepts valid barcodes") {
            withData(
                "96385074", // GTIN-8
                "036000291452", // UPC / GTIN-12
                "4006381333931", // EAN / GTIN-13
                "10614141000415", // GTIN-14
            ) { raw ->
                // when/then
                Gtin.of(raw).value shouldBe raw.padStart(14, '0')
            }
        }

        test("the same barcode in different lengths is equal") {
            // when/then
            Gtin.of("036000291452") shouldBe Gtin.of("0036000291452")
            Gtin.of("036000291452") shouldBe Gtin.of("00036000291452")
        }

        test("trims surrounding whitespace") {
            // when/then
            Gtin.of(" 4006381333931 ").value shouldBe "04006381333931"
        }

        context("rejects invalid barcodes") {
            withData(
                nameFn = { "'$it'" },
                "4006381333932", // wrong check digit
                "400638133393", // truncated EAN-13
                "12345", // unsupported length
                "40063813339A1", // not all digits (letter sorts after '9')
                "4006381333-31", // not all digits (hyphen sorts before '0')
                "",
            ) { raw ->
                // when/then
                Gtin.ofOrNull(raw).shouldBeNull()
                shouldThrow<IllegalArgumentException> { Gtin.of(raw) }
            }
        }

        test("ofOrNull treats a missing barcode as no barcode") {
            // when/then
            Gtin.ofOrNull(null).shouldBeNull()
        }
    })
