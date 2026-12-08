package ru.fit231.lab4.web

import jakarta.validation.Valid
import jakarta.validation.constraints.NotEmpty
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException
import ru.fit231.lab4.application.DishService
import ru.fit231.lab4.application.RestaurantService
import ru.fit231.lab4.domain.Restaurant

data class RestaurantRequest(@field:NotEmpty val name: String, @field:NotEmpty val address: String) {
    fun toDomain() = Restaurant(0, name, address)
}

data class RestaurantResponse(val id: Long, val name: String, val address: String)

private fun Restaurant.toResponse() = RestaurantResponse(id, name, address)

@RestController
@RequestMapping("/api/v1/restaurants")
class RestaurantController(
    private val restaurants: RestaurantService,
    private val dishes: DishService
) {
    @GetMapping
    fun list() = restaurants.list().map { it.toResponse() }

    @GetMapping("/{id}")
    fun find(@PathVariable id: Long) = restaurants.find(id)?.toResponse() ?: notFound(id)

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody request: RestaurantRequest) =
        restaurants.create(request.toDomain()).toResponse()

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @Valid @RequestBody request: RestaurantRequest) =
        restaurants.update(id, request.toDomain())?.toResponse() ?: notFound(id)

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable id: Long) {
        if (!restaurants.delete(id)) notFound(id)
    }

    @GetMapping("/{id}/dishes")
    fun menu(@PathVariable id: Long) = restaurants.menu(id)?.map { it.toResponse() } ?: notFound(id)

    @PostMapping("/{restaurantId}/dishes")
    @ResponseStatus(HttpStatus.CREATED)
    fun addDish(@PathVariable restaurantId: Long, @Valid @RequestBody request: DishRequest) =
        dishes.create(request.toDomain(restaurantId))?.toResponse() ?: notFound(restaurantId)

    private fun notFound(id: Long): Nothing =
        throw ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurant with id=$id not found")
}
