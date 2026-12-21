package nz.pricesnipe.crawler.infrastructure.adapter.outbound.persistence.job

import jakarta.persistence.Column
import jakarta.persistence.Embeddable

@Embeddable
@Suppress("JpaEntityWithValAttributesInspection")
class RetailerSnapshotEmbeddable(
    @Column(nullable = false) val retailerId: String,
    @Column(nullable = false) val baseUrl: String,
    @Column(nullable = false) val discoveryStrategy: String,
    @Column(nullable = false) val fetchStrategy: String,
    @Column(nullable = false) val extractionStrategy: String,
)
