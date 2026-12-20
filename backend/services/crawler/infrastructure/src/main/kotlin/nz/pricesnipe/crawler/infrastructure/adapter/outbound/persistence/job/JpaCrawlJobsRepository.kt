package nz.pricesnipe.crawler.infrastructure.adapter.outbound.persistence.job

import java.util.UUID
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository interface JpaCrawlJobsRepository : JpaRepository<CrawlJobEntity, UUID>
