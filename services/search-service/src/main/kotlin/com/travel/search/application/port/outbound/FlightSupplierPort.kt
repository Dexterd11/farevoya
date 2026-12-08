package com.travel.search.application.port.outbound

import com.travel.search.domain.model.FlightSearch

interface FlightSupplierPort {
    fun search(query: FlightSearch): List<FlightSearch>
}
