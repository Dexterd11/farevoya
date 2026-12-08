package com.farevoya.search.application.usecase

import com.farevoya.search.application.port.inbound.SearchFlightsUseCase
import com.farevoya.search.application.port.outbound.FlightSupplierPort
import com.farevoya.search.model.FlightSearchRequest
import com.farevoya.search.model.FlightSearchResponse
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
