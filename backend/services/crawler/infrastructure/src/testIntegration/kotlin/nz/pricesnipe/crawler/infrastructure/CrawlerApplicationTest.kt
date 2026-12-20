package nz.pricesnipe.crawler.infrastructure

import io.kotest.core.spec.style.FunSpec
import nz.pricesnipe.crawler.infrastructure.support.TestcontainersConfiguration
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import

@SpringBootTest
@Import(TestcontainersConfiguration::class)
class CrawlerApplicationTest :
    FunSpec({
        test("application context loads") {}
    })
