package com.farevoya.search.dto

import com.farevoya.search.model.FlightOffer
import java.time.OffsetDateTime

data class FlightSearchResponse(
    val searchId: String,
    val offers: List<FlightOffer>,
    val searchedAt: OffsetDateTime,
    val partialResults: Boolean = false
)
