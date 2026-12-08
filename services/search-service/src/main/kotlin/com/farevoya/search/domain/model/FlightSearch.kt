package com.farevoya.search.domain.model

import java.time.LocalDate

data class FlightSearch(
    val origin: String,
    val destination: String,
    val departureDate: LocalDate
)
