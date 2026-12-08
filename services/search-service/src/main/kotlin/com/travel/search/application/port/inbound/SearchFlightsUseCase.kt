package com.travel.search.application.port.inbound

import com.travel.search.domain.model.FlightSearch

fun interface SearchFlightsUseCase {
    fun search(query: FlightSearch): List<FlightSearch>
}
