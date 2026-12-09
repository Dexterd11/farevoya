package com.farevoya.search.service

import com.farevoya.search.dto.AirportSuggestion
import com.farevoya.search.model.FlightOffer
import com.farevoya.search.repository.AirportRepository
import org.springframework.stereotype.Service

@Service
class AirportSearchService(
    private val airportRepository: AirportRepository
) {
    fun enrich(offers: List<FlightOffer>): List<FlightOffer> {
        val codes = offers.flatMap { offer ->
            offer.itineraries.flatMap { itinerary ->
                itinerary.segments.flatMap { segment -> listOf(segment.departure.iataCode, segment.arrival.iataCode) }
            }
        }.toSet()
        val names = airportRepository.findNamesByIataCodes(codes)

        return offers.map { offer ->
            offer.copy(
                itineraries = offer.itineraries.map { itinerary ->
                    itinerary.copy(
                        segments = itinerary.segments.map { segment ->
                            segment.copy(
                                departure = segment.departure.copy(name = names[segment.departure.iataCode]),
                                arrival = segment.arrival.copy(name = names[segment.arrival.iataCode])
                            )
                        }
                    )
                }
            )
        }
    }

    fun search(query: String, limit: Int): List<AirportSuggestion> {
        val normalizedQuery = query.trim()
        if (normalizedQuery.length < 2) return emptyList()
        return airportRepository.search(normalizedQuery, limit.coerceIn(1, 10))
    }
}
