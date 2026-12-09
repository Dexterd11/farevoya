package com.farevoya.search.service

import com.farevoya.search.dto.AirportSuggestion
import com.farevoya.search.repository.AirportRepository
import org.springframework.stereotype.Service

@Service
class AirportSearchService(
    private val airportRepository: AirportRepository
) {
    fun search(query: String, limit: Int): List<AirportSuggestion> {
        val normalizedQuery = query.trim()
        if (normalizedQuery.length < 2) return emptyList()
        return airportRepository.search(normalizedQuery, limit.coerceIn(1, 10))
    }
}
