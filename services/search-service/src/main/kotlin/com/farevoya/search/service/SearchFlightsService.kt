package com.farevoya.search.service

import com.farevoya.search.dto.FlightSearchRequest
import com.farevoya.search.dto.FlightSearchResponse
import com.farevoya.search.provider.FlightSupplierPort
import java.time.OffsetDateTime
import java.util.UUID
import org.springframework.stereotype.Service

@Service
class SearchFlightsService(
    private val supplier: FlightSupplierPort
) : SearchFlightsUseCase {
    override fun search(request: FlightSearchRequest): FlightSearchResponse =
        FlightSearchResponse(
            searchId = UUID.randomUUID().toString(),
            offers = supplier.search(request),
            searchedAt = OffsetDateTime.now()
        )
}
