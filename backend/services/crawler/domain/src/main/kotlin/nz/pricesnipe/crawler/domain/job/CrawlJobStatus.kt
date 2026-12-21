package nz.pricesnipe.crawler.domain.job

enum class CrawlJobStatus(
    val isFinished: Boolean,
) {
    PENDING(false),
    RUNNING(false),
    COMPLETED(true),
    COMPLETED_WITH_ERRORS(true),
    FAILED(true),
}
