package com.farevoya.search.controller

import com.farevoya.search.dto.FlightSearchRequest
import com.farevoya.search.dto.FlightSearchResponse
import com.farevoya.search.dto.AirportSuggestion
import com.farevoya.search.service.AirportSearchService
import com.farevoya.search.service.SearchFlightsUseCase
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import jakarta.validation.Valid
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/searches")
class SearchController(
    private val searchFlights: SearchFlightsUseCase,
    private val airportSearch: AirportSearchService
) {
    @GetMapping("/airports")
    fun airports(
        @RequestParam query: String,
        @RequestParam(defaultValue = "8") limit: Int
    ): List<AirportSuggestion> = airportSearch.search(query, limit)

    @PostMapping(consumes = [MediaType.APPLICATION_JSON_VALUE], produces = [MediaType.APPLICATION_JSON_VALUE])
    fun search(@Valid @RequestBody request: FlightSearchRequest): FlightSearchResponse =
        searchFlights.search(request)
}
