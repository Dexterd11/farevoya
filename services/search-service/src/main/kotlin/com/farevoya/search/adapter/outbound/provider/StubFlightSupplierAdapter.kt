package com.farevoya.search.adapter.outbound.provider

import com.farevoya.search.application.port.outbound.FlightSupplierPort
import com.farevoya.search.model.FlightOffer
import com.farevoya.search.model.FlightSearchRequest
import org.springframework.stereotype.Component

@Component
class StubFlightSupplierAdapter : FlightSupplierPort {
    override fun search(request: FlightSearchRequest): List<FlightOffer> = emptyList()
}
