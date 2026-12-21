package nz.pricesnipe.crawler.domain.common

import java.net.URI

@JvmInline
value class WebUrl
private constructor(
    val value: URI,
) {
    init {
        require(value.scheme?.lowercase() in setOf("http", "https") && value.host != null) {
            "Must be an absolute http(s) URL: $value"
        }
    }

    override fun toString(): String = value.toString()

    companion object {
        fun of(raw: String): WebUrl = WebUrl(URI.create(raw))
    }
}
