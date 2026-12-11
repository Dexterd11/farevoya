package com.farevoya.chat.provider

import com.farevoya.chat.dto.AffiliateLinkResponse
import com.farevoya.chat.dto.BookingLink
import com.farevoya.chat.search.dto.FlightSearchRequest
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException
import org.springframework.web.util.UriComponentsBuilder

class AffiliateServiceUnavailableException(cause: Throwable) : RuntimeException("Affiliate service is unavailable", cause)

@Component
class AffiliateLinkClient(
    @Value("\${affiliate-service.base-url:http://affiliate-service:8080}") baseUrl: String
) {
    private val client = RestClient.builder().baseUrl(baseUrl).build()

    fun links(request: FlightSearchRequest): List<BookingLink> = listOf("KIWI", "AVIASALES").mapNotNull { provider ->
        runCatching { getLink(provider, request) }.getOrNull()
    }

    private fun getLink(provider: String, request: FlightSearchRequest): BookingLink? = try {
        val uri = UriComponentsBuilder
            .fromPath("/api/v1/affiliate/getLink")
            .queryParam("provider", provider)
            .queryParam("origin", request.origin)
            .queryParam("destination", request.destination)
            .queryParam("departureDate", request.departureDate)
            .apply { request.returnDate?.let { queryParam("returnDate", it) } }
            .queryParam("adults", request.adults)
            .queryParam("currency", request.currency)
            .queryParam("cabinClass", request.cabinClass)
            .build()
            .encode()
            .toUri()
        val response = client.get().uri(uri).retrieve().body(AffiliateLinkResponse::class.java)
            ?: return null
        BookingLink(response.provider, "View current prices on ${displayName(response.provider)}", response.url)
    } catch (exception: RestClientException) {
        throw AffiliateServiceUnavailableException(exception)
    }

    private fun displayName(provider: String): String = when (provider.uppercase()) {
        "KIWI" -> "Kiwi"
        "AVIASALES" -> "Aviasales"
        else -> provider
    }
}
