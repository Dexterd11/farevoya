package com.farevoya.search.dto

import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.LocalDate

data class FlightSearchRequest(
    @field:NotBlank
    val origin: String,
    @field:NotBlank
    val destination: String,
    @field:NotNull
    val departureDate: LocalDate,
    val returnDate: LocalDate? = null,
    @field:Min(1)
    @field:Max(9)
    val adults: Int = 1,
    val cabinClass: CabinClass = CabinClass.ECONOMY,
    val currency: String = "EUR",
    val directOnly: Boolean = false,
    @field:Min(0)
    @field:Max(9)
    val maxStops: Int? = null,
    @field:Min(1)
    val page: Int = 1,
    @field:Min(1)
    @field:Max(100)
    val pageSize: Int = 20
)

enum class CabinClass {
    ECONOMY,
    PREMIUM_ECONOMY,
    BUSINESS,
    FIRST
}
