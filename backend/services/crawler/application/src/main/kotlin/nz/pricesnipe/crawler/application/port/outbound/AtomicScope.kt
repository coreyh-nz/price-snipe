package nz.pricesnipe.crawler.application.port.outbound

/**
 * Runs a block of work as one atomic unit (a transaction): either all of its changes are committed
 * or, if it throws, none are.
 */
interface AtomicScope {
    operator fun <T> invoke(block: () -> T): T
}
