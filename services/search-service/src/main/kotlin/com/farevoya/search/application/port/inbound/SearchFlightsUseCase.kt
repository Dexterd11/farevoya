package com.farevoya.search.application.port.inbound

import com.farevoya.search.model.FlightSearchRequest
import com.farevoya.search.model.FlightSearchResponse

fun interface SearchFlightsUseCase {
    fun search(request: FlightSearchRequest): FlightSearchResponse
}
