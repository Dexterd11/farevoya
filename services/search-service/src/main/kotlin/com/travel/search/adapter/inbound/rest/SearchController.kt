package com.travel.search.adapter.inbound.rest

import com.travel.search.application.port.inbound.SearchFlightsUseCase
import com.travel.search.domain.model.FlightSearch
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/searches")
class SearchController(private val searchFlights: SearchFlightsUseCase) {
    @PostMapping
    fun search(@RequestBody query: FlightSearch): List<FlightSearch> = searchFlights.search(query)
}
