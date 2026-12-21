package nz.pricesnipe.crawler.domain.common

import java.time.Instant

interface DomainEvent {
    val occurredAt: Instant
}
