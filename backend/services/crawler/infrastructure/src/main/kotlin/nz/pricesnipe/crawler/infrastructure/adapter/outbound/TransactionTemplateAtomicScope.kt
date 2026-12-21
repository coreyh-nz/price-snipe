package nz.pricesnipe.crawler.infrastructure.adapter.outbound

import nz.pricesnipe.crawler.application.port.outbound.AtomicScope
import org.springframework.stereotype.Component
import org.springframework.transaction.support.TransactionOperations

@Component
class TransactionTemplateAtomicScope(
    private val transactions: TransactionOperations,
) : AtomicScope {
    override fun <T> invoke(block: () -> T): T = transactions.execute { block() }
}
