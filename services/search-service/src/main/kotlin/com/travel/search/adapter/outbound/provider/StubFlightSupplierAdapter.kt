package com.travel.search.adapter.outbound.provider

import com.travel.search.application.port.outbound.FlightSupplierPort
import com.travel.search.domain.model.FlightSearch
import org.springframework.stereotype.Component

@Component
class StubFlightSupplierAdapter : FlightSupplierPort {
    override fun search(query: FlightSearch): List<FlightSearch> = listOf(query)
}
