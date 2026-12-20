package nz.pricesnipe.crawler.infrastructure.config

import java.time.InstantSource
import nz.pricesnipe.crawler.application.port.inbound.SubmitCrawlJob
import nz.pricesnipe.crawler.application.port.outbound.AtomicScope
import nz.pricesnipe.crawler.application.port.outbound.CrawlJobs
import nz.pricesnipe.crawler.application.usecase.SubmitCrawlJobUseCase
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class UseCaseConfiguration {
    @Bean
    fun submitCrawlJobUseCase(
        crawlJobs: CrawlJobs,
        atomicScope: AtomicScope,
        instantSource: InstantSource,
    ): SubmitCrawlJob =
        SubmitCrawlJobUseCase(
            crawlJobs = crawlJobs,
            atomicScope = atomicScope,
            instantSource = instantSource,
        )
}
