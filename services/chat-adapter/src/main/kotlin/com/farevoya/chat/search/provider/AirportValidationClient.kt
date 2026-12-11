package com.farevoya.chat.search.provider

import com.farevoya.chat.search.dto.AirportSuggestion
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException

class AirportValidationUnavailableException(cause: Throwable) : RuntimeException("Airport validation is unavailable", cause)

fun interface AirportValidationClient {
    fun exists(iataCode: String): Boolean
}

@Component
class SearchServiceAirportValidationClient(
    @Value("\${search-service.base-url:http://search-service:8080}") baseUrl: String
) : AirportValidationClient {
    private val client = RestClient.builder().baseUrl(baseUrl).build()

    override fun exists(iataCode: String): Boolean = try {
        client.get()
            .uri { builder -> builder.path("/api/v1/airports").queryParam("query", iataCode).queryParam("limit", 10).build() }
            .retrieve()
            .body(Array<AirportSuggestion>::class.java)
            ?.any { it.iataCode.equals(iataCode, ignoreCase = true) }
            ?: false
    } catch (exception: RestClientException) {
        throw AirportValidationUnavailableException(exception)
    }
}
