package com.farevoya.chat.search.service

import com.farevoya.chat.dto.ExtractedFacts
import com.farevoya.chat.search.dto.FlightSearchRequest
import java.time.LocalDate

data class SearchSession(
    val origin: String? = null,
    val destination: String? = null,
    val departureDate: LocalDate? = null,
    val returnDate: LocalDate? = null,
    val departureMonth: String? = null,
    val returnMonth: String? = null,
    val adults: Int? = null,
    val cabinClass: String? = null,
    val preferredAirline: String? = null
) {
    fun merge(facts: ExtractedFacts): SearchSession = copy(
        origin = facts.origin?.toCodeOrNull() ?: origin,
        destination = facts.destination?.toCodeOrNull() ?: destination,
        departureDate = facts.departureDate ?: departureDate,
        returnDate = facts.returnDate ?: returnDate,
        departureMonth = facts.departureMonth ?: departureMonth,
        returnMonth = facts.returnMonth ?: returnMonth,
        adults = facts.adults ?: adults,
        cabinClass = facts.cabinClass ?: cabinClass,
        preferredAirline = facts.preferredAirline ?: preferredAirline
    )

    fun requestOrNull(): FlightSearchRequest? {
        val origin = origin ?: return null
        val destination = destination ?: return null
        val departureDate = departureDate ?: return null
        val returnDate = returnDate ?: return null
        val adults = adults ?: return null
        val cabinClass = cabinClass ?: return null
        return FlightSearchRequest(origin, destination, departureDate, returnDate, adults, cabinClass)
    }

    private fun com.farevoya.chat.dto.LocationDraft.toCodeOrNull(): String? =
        (iataCode ?: text)?.uppercase()?.takeIf { it.matches(IATA_PATTERN) }

    private companion object {
        val IATA_PATTERN = Regex("[A-Z]{3}")
    }
}
