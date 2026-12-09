package com.farevoya.search.service

import com.farevoya.search.dto.FlightSearchRequest
import com.farevoya.search.dto.FlightSearchResponse
import com.farevoya.search.provider.FlightSupplierPort
import java.time.OffsetDateTime
import java.util.UUID
import org.springframework.stereotype.Service

@Service
class SearchFlightsService(
    private val supplier: FlightSupplierPort,
    private val airportSearch: AirportSearchService,
    private val requestValidator: SearchRequestValidator
) : SearchFlightsUseCase {
    override fun search(request: FlightSearchRequest): FlightSearchResponse {
        val validatedRequest = requestValidator.validate(request)
        return FlightSearchResponse(
            searchId = UUID.randomUUID().toString(),
            offers = airportSearch.enrich(supplier.search(validatedRequest)),
            searchedAt = OffsetDateTime.now()
        )
    }
}
