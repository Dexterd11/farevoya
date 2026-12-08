package com.farevoya.search.model

import java.time.LocalDate

data class FlightSearchRequest(
    val origin: String,
    val destination: String,
    val departureDate: LocalDate,
    val returnDate: LocalDate? = null,
    val adults: Int = 1,
    val cabinClass: CabinClass = CabinClass.ECONOMY,
    val currency: String = "EUR",
    val directOnly: Boolean = false
)

enum class CabinClass {
    ECONOMY,
    PREMIUM_ECONOMY,
    BUSINESS,
    FIRST
}
