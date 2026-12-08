package ru.fit231.lab4.application

import org.springframework.stereotype.Service
import ru.fit231.lab4.domain.Dish
import ru.fit231.lab4.domain.DishRepositoryPort

@Service
class DishService(private val repository: DishRepositoryPort) {
    fun list(namePart: String?) = repository.findAll(namePart)

    fun find(id: Long) = repository.findById(id)

    fun create(dish: Dish) = repository.create(dish)

    fun update(id: Long, dish: Dish) = repository.update(dish.copy(id = id))

    fun delete(id: Long) = repository.delete(id)
}
