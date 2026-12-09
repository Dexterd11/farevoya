package com.farevoya.search.exception

import java.time.OffsetDateTime
import org.slf4j.LoggerFactory
import org.springframework.dao.DataAccessException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.client.ResourceAccessException
import org.springframework.web.client.RestClientResponseException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

data class SearchErrorResponse(
    val timestamp: OffsetDateTime,
    val status: Int,
    val error: String,
    val code: String,
    val message: String,
    val field: String? = null
)

@RestControllerAdvice
class SearchExceptionHandler {
    private val logger = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(InvalidSearchRequestException::class)
    fun invalidSearchRequest(exception: InvalidSearchRequestException): ResponseEntity<SearchErrorResponse> =
        ResponseEntity.badRequest().body(exception.toResponse())

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun invalidArguments(exception: MethodArgumentNotValidException): ResponseEntity<SearchErrorResponse> {
        val error = exception.bindingResult.fieldErrors.firstOrNull()
        return ResponseEntity.badRequest().body(
            SearchErrorResponse(
                timestamp = OffsetDateTime.now(),
                status = HttpStatus.BAD_REQUEST.value(),
                error = "Bad Request",
                code = "INVALID_SEARCH_REQUEST",
                message = error?.defaultMessage ?: "Search request is invalid",
                field = error?.field
            )
        )
    }

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun unreadableMessage(): ResponseEntity<SearchErrorResponse> =
        ResponseEntity.badRequest().body(
            SearchErrorResponse(
                timestamp = OffsetDateTime.now(),
                status = HttpStatus.BAD_REQUEST.value(),
                error = "Bad Request",
                code = "INVALID_REQUEST_BODY",
                message = "Search request body is invalid"
            )
        )

    @ExceptionHandler(RestClientResponseException::class)
    fun providerResponse(exception: RestClientResponseException): ResponseEntity<SearchErrorResponse> {
        logger.warn("Flight provider returned HTTP {}", exception.statusCode.value())
        return errorResponse(HttpStatus.BAD_GATEWAY, "PROVIDER_ERROR", "Flight provider could not process the search")
    }

    @ExceptionHandler(ResourceAccessException::class)
    fun providerUnavailable(): ResponseEntity<SearchErrorResponse> =
        errorResponse(HttpStatus.SERVICE_UNAVAILABLE, "PROVIDER_UNAVAILABLE", "Flight provider is temporarily unavailable")

    @ExceptionHandler(DataAccessException::class)
    fun databaseUnavailable(exception: DataAccessException): ResponseEntity<SearchErrorResponse> {
        logger.error("Search database operation failed", exception)
        return errorResponse(HttpStatus.SERVICE_UNAVAILABLE, "DATABASE_UNAVAILABLE", "Search data is temporarily unavailable")
    }

    @ExceptionHandler(Exception::class)
    fun unexpected(exception: Exception): ResponseEntity<SearchErrorResponse> {
        logger.error("Unexpected search-service error", exception)
        return errorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "The search could not be completed")
    }

    private fun InvalidSearchRequestException.toResponse() = SearchErrorResponse(
        timestamp = OffsetDateTime.now(),
        status = HttpStatus.BAD_REQUEST.value(),
        error = "Bad Request",
        code = "INVALID_SEARCH_REQUEST",
        message = message,
        field = field
    )

    private fun errorResponse(status: HttpStatus, code: String, message: String) =
        ResponseEntity.status(status).body(
            SearchErrorResponse(
                timestamp = OffsetDateTime.now(),
                status = status.value(),
                error = status.reasonPhrase,
                code = code,
                message = message
            )
        )
}
