package nz.pricesnipe.crawler.infrastructure.config

import java.time.InstantSource
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class InstantSourceConfiguration {
    @Bean fun instantSource(): InstantSource = InstantSource.system()
}
