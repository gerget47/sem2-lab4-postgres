package ru.fit231.lab4.application

import org.springframework.stereotype.Service
import ru.fit231.lab4.domain.User
import ru.fit231.lab4.domain.UserRepositoryPort

@Service
class UserService(private val repository: UserRepositoryPort) {
    fun list() = repository.findAll()

    fun find(id: Long) = repository.findById(id)

    @Synchronized
    fun create(user: User): CreateResult<User> {
        val existing = repository.findByEmail(user.email)
        if (existing != null) return CreateResult(existing, created = false)
        return CreateResult(repository.create(user), created = true)
    }

    @Synchronized
    fun update(id: Long, user: User): User? {
        if (repository.findById(id) == null) return null
        val existing = repository.findByEmail(user.email)
        if (existing != null && existing.id != id) {
            throw DuplicateKeyException("User with this email already exists")
        }
        return repository.update(user.copy(id = id))
    }

    @Synchronized
    fun delete(id: Long) = repository.delete(id)
}
