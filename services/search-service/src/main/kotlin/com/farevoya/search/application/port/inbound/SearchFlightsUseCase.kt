package com.farevoya.search.application.port.inbound

import com.farevoya.search.domain.model.FlightSearch

fun interface SearchFlightsUseCase {
    fun search(query: FlightSearch): List<FlightSearch>
}
