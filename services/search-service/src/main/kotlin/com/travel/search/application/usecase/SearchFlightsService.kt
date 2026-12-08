package com.travel.search.application.usecase

import com.travel.search.application.port.inbound.SearchFlightsUseCase
import com.travel.search.application.port.outbound.FlightSupplierPort
import com.travel.search.domain.model.FlightSearch
import org.springframework.stereotype.Service

@Service
class SearchFlightsService(
    private val supplier: FlightSupplierPort
) : SearchFlightsUseCase {
    override fun search(query: FlightSearch): List<FlightSearch> = supplier.search(query)
}
