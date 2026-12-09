package com.farevoya.search.controller

import com.farevoya.search.dto.AirlineSuggestion
import com.farevoya.search.dto.AirportSuggestion
import com.farevoya.search.service.AirlineSearchService
import com.farevoya.search.service.AirportSearchService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1")
class LookupController(
    private val airportSearch: AirportSearchService,
    private val airlineSearch: AirlineSearchService
) {
    @GetMapping("/airports")
    fun airports(
        @RequestParam query: String,
        @RequestParam(defaultValue = "8") limit: Int
    ): List<AirportSuggestion> = airportSearch.search(query, limit)

    @GetMapping("/airlines")
    fun airlines(
        @RequestParam query: String,
        @RequestParam(defaultValue = "8") limit: Int
    ): List<AirlineSuggestion> = airlineSearch.search(query, limit)

}
