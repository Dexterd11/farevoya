package com.farevoya.search.service

import com.farevoya.search.dto.FlightSearchRequest
import com.farevoya.search.dto.FlightSearchResponse

fun interface SearchFlightsUseCase {
    fun search(request: FlightSearchRequest): FlightSearchResponse
}
