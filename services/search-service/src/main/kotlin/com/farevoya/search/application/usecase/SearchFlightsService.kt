package com.farevoya.search.application.usecase

import com.farevoya.search.application.port.inbound.SearchFlightsUseCase
import com.farevoya.search.application.port.outbound.FlightSupplierPort
import com.farevoya.search.domain.model.FlightSearch
import org.springframework.stereotype.Service

@Service
class SearchFlightsService(
    private val supplier: FlightSupplierPort
) : SearchFlightsUseCase {
    override fun search(query: FlightSearch): List<FlightSearch> = supplier.search(query)
}
