package ru.fit231.lab4.web

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import org.springframework.web.server.ResponseStatusException
import ru.fit231.lab4.application.DuplicateKeyException
import ru.fit231.lab4.application.InvalidOrderException

data class ErrorResponse(val status: Int, val error: String, val message: String)

@RestControllerAdvice
class ApiErrors {
    @ExceptionHandler(ResponseStatusException::class)
    fun statusError(exception: ResponseStatusException): ResponseEntity<ErrorResponse> {
        val status = HttpStatus.valueOf(exception.statusCode.value())
        return ResponseEntity.status(status).body(
            ErrorResponse(status.value(), status.reasonPhrase, exception.reason ?: status.reasonPhrase)
        )
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun invalidFields(exception: MethodArgumentNotValidException): ResponseEntity<ErrorResponse> {
        val fieldError = exception.bindingResult.fieldErrors.first()
        return invalidRequest("${fieldError.field}: ${fieldError.defaultMessage}")
    }

    @ExceptionHandler(DuplicateKeyException::class, InvalidOrderException::class)
    fun invalidOperation(exception: RuntimeException) =
        invalidRequest(exception.message ?: "Invalid request")

    @ExceptionHandler(HttpMessageNotReadableException::class, MethodArgumentTypeMismatchException::class)
    fun unreadableRequest() = invalidRequest("Invalid request")

    private fun invalidRequest(message: String): ResponseEntity<ErrorResponse> =
        ResponseEntity.badRequest().body(ErrorResponse(400, "Bad Request", message))
}
