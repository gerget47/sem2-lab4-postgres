package ru.fit231.lab4.web

import jakarta.validation.Valid
import jakarta.validation.constraints.NotEmpty
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException
import ru.fit231.lab4.application.OrderService
import ru.fit231.lab4.domain.Order
import ru.fit231.lab4.domain.OrderStatus
import java.time.OffsetDateTime
import java.time.ZoneOffset

data class OrderCreateRequest(val userId: Long, @field:NotEmpty val dishIds: Set<Long?>)
data class OrderStatusRequest(val status: OrderStatus)

data class OrderResponse(
    val id: Long,
    val userId: Long,
    val status: OrderStatus,
    val createdAt: OffsetDateTime,
    val dishes: List<DishResponse>
)

private fun Order.toResponse() =
    OrderResponse(id, user.id, status, createdAt.atOffset(ZoneOffset.UTC), dishes.map { it.toResponse() })

@RestController
@RequestMapping("/api/v1/orders")
class OrderController(private val orders: OrderService) {
    @GetMapping
    fun list(@RequestParam(required = false) userId: Long?, @RequestParam(required = false) status: OrderStatus?) =
        orders.list(userId, status).map { it.toResponse() }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody request: OrderCreateRequest) =
        orders.create(request.userId, request.dishIds).toResponse()

    @GetMapping("/{id}")
    fun find(@PathVariable id: Long) = orders.find(id)?.toResponse() ?: notFound(id)

    @PatchMapping("/{id}/status")
    fun updateStatus(@PathVariable id: Long, @RequestBody request: OrderStatusRequest) =
        orders.updateStatus(id, request.status)?.toResponse() ?: notFound(id)

    private fun notFound(id: Long): Nothing =
        throw ResponseStatusException(HttpStatus.NOT_FOUND, "Order with id=$id not found")
}
