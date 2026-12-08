package ru.fit231.lab4.application

import org.springframework.stereotype.Service
import ru.fit231.lab4.domain.Order
import ru.fit231.lab4.domain.OrderRepositoryPort
import ru.fit231.lab4.domain.OrderStatus

class InvalidOrderException(message: String) : RuntimeException(message)

@Service
class OrderService(private val repository: OrderRepositoryPort) {
    fun list(userId: Long?, status: OrderStatus?) = repository.findAll(userId, status)

    fun find(id: Long) = repository.findById(id)

    fun create(userId: Long, dishIds: Set<Long?>): Order {
        val selected = dishIds.filterNotNull().toSet()
        if (selected.isEmpty() || selected.size != dishIds.size) {
            throw InvalidOrderException("Enter valid dish IDs")
        }
        return repository.create(userId, selected) ?: throw InvalidOrderException("User or dish not found")
    }

    fun updateStatus(id: Long, next: OrderStatus): Order? {
        val order = repository.findById(id) ?: return null
        if (!order.status.canChangeTo(next)) {
            throw InvalidOrderException("Cannot change status from ${order.status} to $next")
        }

        return repository.updateStatus(id, order.status, next)
            ?: throw InvalidOrderException("Order status changed during update")
    }
}
