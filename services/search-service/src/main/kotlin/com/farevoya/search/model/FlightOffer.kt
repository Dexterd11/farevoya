package com.farevoya.search.model

data class FlightOffer(
    val id: String,
    val price: Money,
    val itineraries: List<Itinerary>,
    val validatingAirline: Airline? = null,
    val baggage: Baggage? = null,
    val source: String,
    val provider: String = source,
    val bookingUrl: String? = null,
    val fareBrand: String? = null,
    val cached: Boolean = false
)
