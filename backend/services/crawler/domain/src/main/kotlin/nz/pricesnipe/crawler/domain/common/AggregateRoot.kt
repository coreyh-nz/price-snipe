package nz.pricesnipe.crawler.domain.common

/**
 * Base for aggregate roots: identity-based equality plus a buffer of domain events recorded by
 * state changes.
 */
abstract class AggregateRoot<ID : Any, E : DomainEvent> {
    abstract val id: ID

    private val pendingEvents = mutableListOf<E>()

    protected fun record(event: E) {
        pendingEvents += event
    }

    /** Returns the events recorded since the last call, and clears them. */
    fun pullEvents(): List<E> = pendingEvents.toList().also { pendingEvents.clear() }

    final override fun equals(other: Any?): Boolean =
        other is AggregateRoot<*, *> && other::class == this::class && other.id == id

    final override fun hashCode(): Int = id.hashCode()
}
