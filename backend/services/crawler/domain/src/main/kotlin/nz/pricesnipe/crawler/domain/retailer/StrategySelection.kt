package nz.pricesnipe.crawler.domain.retailer

/** Name of a crawl strategy implementation. */
@JvmInline
value class StrategyKey(
    val value: String,
) {
    init {
        require(PATTERN.matches(value)) { "Strategy key must be lowercase kebab-case: '$value'" }
    }

    private companion object {
        val PATTERN = Regex("[a-z0-9]+(-[a-z0-9]+)*")
    }
}

/**
 * Which strategies a job uses for each step of a crawl:
 * - [discovery]: turns the job's scope into the first tasks (e.g. page 1 of a Shopify collection)
 * - [fetch]: how a task's page is retrieved (plain HTTP, JSON API, headless browser, ...)
 * - [extraction]: turns a fetched page into observations and follow-up tasks
 */
data class StrategySelection(
    val discovery: StrategyKey,
    val fetch: StrategyKey,
    val extraction: StrategyKey,
)
