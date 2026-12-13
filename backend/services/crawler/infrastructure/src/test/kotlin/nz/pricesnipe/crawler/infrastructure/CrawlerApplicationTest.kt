package nz.pricesnipe.crawler.infrastructure

import io.kotest.core.spec.style.FunSpec
import io.kotest.extensions.spring.SpringExtension
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest
class CrawlerApplicationTest :
    FunSpec({
        extension(SpringExtension())

        test("application context loads") {}
    })
