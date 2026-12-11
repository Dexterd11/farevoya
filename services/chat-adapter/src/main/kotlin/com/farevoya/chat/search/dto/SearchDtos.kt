package com.farevoya.chat.search.dto

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import java.math.BigDecimal
import java.time.LocalDate

data class FlightSearchRequest(
    val origin: String,
    val destination: String,
    val departureDate: LocalDate,
    val returnDate: LocalDate? = null,
    val adults: Int = 1,
    val cabinClass: String = "ECONOMY",
    val currency: String = "EUR",
    val directOnly: Boolean = false
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class FlightSearchResponse(
    val offers: List<FlightOffer> = emptyList(),
    val totalOffers: Int = 0,
    val cached: Boolean = false
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class FlightOffer(
    val price: Money,
    val itineraries: List<Itinerary> = emptyList(),
    val source: String = "",
    val provider: String = source,
    val cached: Boolean = false
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class Money(
    val amount: BigDecimal,
    val currency: String
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class Itinerary(
    val segments: List<Segment> = emptyList(),
    val duration: String = ""
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class Segment(
    val departure: Airport,
    val arrival: Airport,
    val marketingAirline: Airline,
    val flightNumber: String = ""
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class Airport(val iataCode: String)

@JsonIgnoreProperties(ignoreUnknown = true)
data class Airline(
    val iataCode: String,
    val name: String? = null
)
