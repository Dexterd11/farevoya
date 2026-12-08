package com.farevoya.search.provider

import com.farevoya.search.model.FlightOffer
import com.farevoya.search.dto.FlightSearchRequest

interface FlightSupplierPort {
    fun search(request: FlightSearchRequest): List<FlightOffer>
}
