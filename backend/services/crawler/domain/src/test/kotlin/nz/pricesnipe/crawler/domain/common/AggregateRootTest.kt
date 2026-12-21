package nz.pricesnipe.crawler.domain.common

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import java.time.Instant

class AggregateRootTest :
    FunSpec({
        test("aggregates of the same type with the same id are equal, whatever their state") {
            // given
            val a = Order("order-1").apply { place() }
            val b = Order("order-1")

            // when/then
            a shouldBe b
            a.hashCode() shouldBe b.hashCode()
        }

        test("aggregates with different ids are not equal") {
            // when/then
            Order("order-1") shouldNotBe Order("order-2")
        }

        test("aggregates of different types are not equal even with the same id") {
            // when/then
            Order("id-1") shouldNotBe Invoice("id-1")
        }

        test("an aggregate is not equal to something that isn't an aggregate") {
            // when/then
            Order("order-1") shouldNotBe "order-1"
        }

        test("pulling events returns them in order and clears the buffer") {
            // given
            val order = Order("order-1")
            order.place()
            order.place()

            // when
            val events = order.pullEvents()

            // then
            events shouldContainExactly listOf(Placed(EPOCH), Placed(EPOCH))
            order.pullEvents().shouldBeEmpty()
        }
    }) {
    private data class Placed(override val occurredAt: Instant) : DomainEvent

    private class Order(override val id: String) : AggregateRoot<String, Placed>() {
        fun place() = record(Placed(EPOCH))
    }

    private class Invoice(override val id: String) : AggregateRoot<String, Nothing>()

    private companion object {
        val EPOCH: Instant = Instant.EPOCH
    }
}
