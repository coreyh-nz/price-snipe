package nz.pricesnipe.crawler.infrastructure.adapter.outbound.persistence.job

import jakarta.persistence.Column
import jakarta.persistence.Embedded
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.Version
import java.time.Instant
import java.util.UUID
import nz.pricesnipe.crawler.domain.job.CrawlJobStatus

@Entity
@Table(name = "crawl_job")
@Suppress("JpaEntityWithValAttributesInspection")
class CrawlJobEntity(
    @Id val id: UUID,
    @Embedded val retailer: RetailerSnapshotEmbeddable,
    @Enumerated(EnumType.STRING) @Column(nullable = false) val scopeType: CrawlScopeType,
    val scopeCategoryId: String?,
    @Column(nullable = false) val submittedAt: Instant,
    @Enumerated(EnumType.STRING) @Column(nullable = false) var status: CrawlJobStatus,
    @Column(nullable = false) var pendingTasks: Int,
    @Column(nullable = false) var succeededTasks: Int,
    @Column(nullable = false) var failedTasks: Int,
    var startedAt: Instant?,
    var finishedAt: Instant?,
    @Version var version: Long? = null,
)

enum class CrawlScopeType {
    CATEGORY,
    FULL_CATALOG,
}
