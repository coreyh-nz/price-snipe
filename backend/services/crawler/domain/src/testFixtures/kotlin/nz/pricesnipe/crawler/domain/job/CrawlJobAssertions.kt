package nz.pricesnipe.crawler.domain.job

import io.kotest.assertions.assertSoftly
import io.kotest.matchers.shouldBe

infix fun CrawlJob.shouldHaveSameStateAs(expected: CrawlJob) =
    assertSoftly(this) {
        id shouldBe expected.id
        retailer shouldBe expected.retailer
        scope shouldBe expected.scope
        submittedAt shouldBe expected.submittedAt
        status shouldBe expected.status
        pendingTasks shouldBe expected.pendingTasks
        succeededTasks shouldBe expected.succeededTasks
        failedTasks shouldBe expected.failedTasks
        startedAt shouldBe expected.startedAt
        finishedAt shouldBe expected.finishedAt
    }
