package com.farevoya.search.application.port.outbound

import com.farevoya.search.domain.model.FlightSearch

interface FlightSupplierPort {
    fun search(query: FlightSearch): List<FlightSearch>
}
