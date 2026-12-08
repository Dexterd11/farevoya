package com.farevoya.search.model

import java.time.Duration

data class Itinerary(
    val segments: List<FlightSegment>,
    val duration: Duration
)
