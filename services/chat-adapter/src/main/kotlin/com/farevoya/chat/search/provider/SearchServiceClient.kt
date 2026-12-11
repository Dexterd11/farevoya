package com.farevoya.chat.search.provider

import com.farevoya.chat.search.dto.FlightSearchRequest
import com.farevoya.chat.search.dto.FlightSearchResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException

class SearchServiceUnavailableException(cause: Throwable) : RuntimeException("Search service is unavailable", cause)

fun interface FlightSearchClient {
    fun search(request: FlightSearchRequest): FlightSearchResponse
}

@Component
class SearchServiceClient(
    @Value("\${search-service.base-url:http://search-service:8080}") baseUrl: String
) : FlightSearchClient {
    private val client = RestClient.builder().baseUrl(baseUrl).build()

    override fun search(request: FlightSearchRequest): FlightSearchResponse = try {
        client.post()
            .uri("/api/v1/searches")
            .body(request)
            .retrieve()
            .body(FlightSearchResponse::class.java)
            ?: FlightSearchResponse()
    } catch (exception: RestClientException) {
        throw SearchServiceUnavailableException(exception)
    }
}
