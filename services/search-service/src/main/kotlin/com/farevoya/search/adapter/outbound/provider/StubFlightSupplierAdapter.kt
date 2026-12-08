package com.farevoya.search.adapter.outbound.provider

import com.farevoya.search.application.port.outbound.FlightSupplierPort
import com.farevoya.search.domain.model.FlightSearch
import org.springframework.stereotype.Component

@Component
class StubFlightSupplierAdapter : FlightSupplierPort {
    override fun search(query: FlightSearch): List<FlightSearch> = listOf(query)
}
