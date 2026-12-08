package ru.fit231.lab4.web

import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.validation.Valid
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.NotNull
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException
import ru.fit231.lab4.application.UserService
import ru.fit231.lab4.domain.User

data class UserRequest(
    @field:NotEmpty @field:Email val email: String,
    @field:NotEmpty val firstName: String,
    @field:NotEmpty val lastName: String,
    @param:JsonProperty("isActive") @field:NotNull val isActive: Boolean? = true
) {
    fun toDomain() = User(0, email, firstName, lastName, requireNotNull(isActive))
}

data class UserUpdateRequest(
    @field:NotEmpty @field:Email val email: String,
    @field:NotEmpty val firstName: String,
    @field:NotEmpty val lastName: String,
    @param:JsonProperty("isActive") @field:NotNull val isActive: Boolean?
) {
    fun toDomain() = User(0, email, firstName, lastName, requireNotNull(isActive))
}

data class UserResponse(
    val id: Long,
    val email: String,
    val firstName: String,
    val lastName: String,
    @get:JsonProperty("isActive") val isActive: Boolean
)

private fun User.toResponse() = UserResponse(id, email, firstName, lastName, isActive)

@RestController
@RequestMapping("/api/v1/users")
class UserController(private val service: UserService) {
    @GetMapping
    fun list() =
        service.list().map { it.toResponse() }

    @GetMapping("/{id}")
    fun find(@PathVariable id: Long): UserResponse =
        service.find(id)?.toResponse() ?: notFound(id)

    @PostMapping
    fun create(@Valid @RequestBody request: UserRequest): ResponseEntity<UserResponse> {
        val result = service.create(request.toDomain())
        val status = if (result.created) HttpStatus.CREATED else HttpStatus.OK
        return ResponseEntity.status(status).body(result.value.toResponse())
    }

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @Valid @RequestBody request: UserUpdateRequest): UserResponse =
        service.update(id, request.toDomain())?.toResponse() ?: notFound(id)

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable id: Long) {
        if (!service.delete(id)) notFound(id)
    }

    private fun notFound(id: Long): Nothing =
        throw ResponseStatusException(HttpStatus.NOT_FOUND, "User with id=$id not found")
}
