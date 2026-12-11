package com.farevoya.chat.dto

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import java.time.LocalDate

data class AiInterpretationRequest(
    val message: String,
    val locale: String,
    val timezone: String,
    val referenceDate: LocalDate
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class ExtractedFacts(
    val origin: LocationDraft? = null,
    val destination: LocationDraft? = null,
    val departureDate: LocalDate? = null,
    val returnDate: LocalDate? = null,
    val departureMonth: String? = null,
    val returnMonth: String? = null,
    val adults: Int? = null,
    val cabinClass: String? = null,
    val preferredAirline: String? = null
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class LocationDraft(
    val text: String? = null,
    val iataCode: String? = null
)
