package ru.fit231.lab4.infrastructure.db

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.OrderBy
import jakarta.persistence.Table
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import ru.fit231.lab4.domain.Restaurant
import ru.fit231.lab4.domain.RestaurantRepositoryPort

@Entity
@Table(name = "restaurants")
class RestaurantEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Column(nullable = false, columnDefinition = "text")
    var name: String = "",
    @Column(nullable = false, columnDefinition = "text")
    var address: String = "",
    @OneToMany(mappedBy = "restaurant")
    @OrderBy("id ASC")
    var dishes: MutableList<DishEntity> = mutableListOf()
) {
    fun toDomain() = Restaurant(requireNotNull(id), name, address)
}

interface RestaurantJpaRepository : JpaRepository<RestaurantEntity, Long> {
    fun findAllByOrderByIdAsc(): List<RestaurantEntity>

    @EntityGraph(attributePaths = ["dishes"])
    fun findWithDishesById(id: Long): RestaurantEntity?
}

@Repository
class RestaurantJpaAdapter(private val repository: RestaurantJpaRepository) : RestaurantRepositoryPort {
    override fun findAll() = repository.findAllByOrderByIdAsc().map { it.toDomain() }

    override fun findById(id: Long) = repository.findById(id).orElse(null)?.toDomain()

    override fun create(restaurant: Restaurant) =
        repository.save(RestaurantEntity(name = restaurant.name, address = restaurant.address)).toDomain()

    @Transactional
    override fun update(restaurant: Restaurant): Restaurant? {
        val entity = repository.findById(restaurant.id).orElse(null) ?: return null
        entity.name = restaurant.name
        entity.address = restaurant.address
        return entity.toDomain()
    }

    @Transactional
    override fun delete(id: Long): Boolean {
        val entity = repository.findById(id).orElse(null) ?: return false
        repository.delete(entity)
        return true
    }

    override fun findMenu(id: Long) = repository.findWithDishesById(id)?.dishes?.map { it.toDomain() }
}
