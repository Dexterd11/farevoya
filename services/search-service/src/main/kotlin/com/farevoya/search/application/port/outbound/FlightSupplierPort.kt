package com.farevoya.search.application.port.outbound

import com.farevoya.search.model.FlightSearchRequest
import com.farevoya.search.model.FlightOffer

interface FlightSupplierPort {
    fun search(request: FlightSearchRequest): List<FlightOffer>
}
