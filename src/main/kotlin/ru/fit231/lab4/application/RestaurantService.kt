package ru.fit231.lab4.application

import org.springframework.stereotype.Service
import ru.fit231.lab4.domain.Restaurant
import ru.fit231.lab4.domain.RestaurantRepositoryPort

@Service
class RestaurantService(private val repository: RestaurantRepositoryPort) {
    fun list() = repository.findAll()

    fun find(id: Long) = repository.findById(id)

    fun create(restaurant: Restaurant) = repository.create(restaurant)

    fun update(id: Long, restaurant: Restaurant) = repository.update(restaurant.copy(id = id))

    fun delete(id: Long) = repository.delete(id)

    fun menu(id: Long) = repository.findMenu(id)
}
