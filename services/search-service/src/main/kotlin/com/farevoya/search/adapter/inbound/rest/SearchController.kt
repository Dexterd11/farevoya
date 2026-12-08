package com.farevoya.search.adapter.inbound.rest

import com.farevoya.search.application.port.inbound.SearchFlightsUseCase
import com.farevoya.search.model.FlightSearchRequest
import com.farevoya.search.model.FlightSearchResponse
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/searches")
class SearchController(private val searchFlights: SearchFlightsUseCase) {
    @PostMapping
    fun search(@RequestBody request: FlightSearchRequest): FlightSearchResponse = searchFlights.search(request)
}
