package com.farevoya.search.model

import java.time.OffsetDateTime

data class FlightSearchResponse(
    val searchId: String,
    val offers: List<FlightOffer>,
    val searchedAt: OffsetDateTime,
    val partialResults: Boolean = false
)
