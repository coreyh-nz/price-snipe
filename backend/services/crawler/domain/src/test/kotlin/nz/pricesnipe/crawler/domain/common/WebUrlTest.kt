package nz.pricesnipe.crawler.domain.common

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withData
import io.kotest.matchers.shouldBe
import java.net.URI

class WebUrlTest :
    FunSpec({
        context("accepts absolute http(s) URLs") {
            withData(
                "http://shop.example.co.nz",
                "https://shop.example.co.nz/products.json?page=1",
                "HTTPS://shop.example.co.nz", // schemes are case-insensitive
            ) { url ->
                // when/then
                WebUrl.of(url).value shouldBe URI(url)
            }
        }

        context("rejects anything else") {
            withData(
                nameFn = { "'$it'" },
                "/products.json", // not absolute
                "ftp://shop.example.co.nz", // absolute, but not http(s)
                "mailto:sales@shop.example.co.nz", // absolute, but not http(s)
                "https:products.json", // no host
                "https://shop.example.co.nz/a b", // malformed
            ) { url ->
                // when/then
                shouldThrow<IllegalArgumentException> { WebUrl.of(url) }
            }
        }

        test("prints as the bare URL") {
            // when/then
            WebUrl.of("https://shop.example.co.nz").toString() shouldBe "https://shop.example.co.nz"
        }
    })
