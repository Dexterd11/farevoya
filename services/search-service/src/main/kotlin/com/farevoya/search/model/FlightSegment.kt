package com.farevoya.search.model

import com.farevoya.search.dto.CabinClass
import java.time.Duration
import java.time.OffsetDateTime

data class FlightSegment(
    val departure: Airport,
    val arrival: Airport,
    val departureAt: OffsetDateTime,
    val arrivalAt: OffsetDateTime,
    val marketingAirline: Airline,
    val operatingAirline: Airline? = null,
    val flightNumber: String,
    val duration: Duration,
    val aircraft: String? = null,
    val cabinClass: CabinClass = CabinClass.ECONOMY
)
