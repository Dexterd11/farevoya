package com.farevoya.search.service

import com.farevoya.search.dto.AirlineSuggestion
import com.farevoya.search.repository.AirlineRepository
import org.springframework.stereotype.Service

@Service
class AirlineSearchService(
    private val repository: AirlineRepository
) {
    fun search(query: String, limit: Int): List<AirlineSuggestion> {
        val normalizedQuery = query.trim()
        if (normalizedQuery.length < 2) return emptyList()
        return repository.find(normalizedQuery, limit.coerceIn(1, 10))
    }
}
