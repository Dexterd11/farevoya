package com.farevoya.search.dto

import com.farevoya.search.model.FlightOffer
import java.time.OffsetDateTime

data class FlightSearchResponse(
    val searchId: String,
    val offers: List<FlightOffer>,
    val searchedAt: OffsetDateTime,
    val partialResults: Boolean = false,
    val cached: Boolean = false,
    val totalOffers: Int = offers.size,
    val page: Int = 1,
    val pageSize: Int = offers.size,
    val totalPages: Int = if (pageSize == 0) 0 else (totalOffers + pageSize - 1) / pageSize,
    val aggregations: SearchAggregations = SearchAggregations()
)

data class SearchAggregations(
    val bySource: Map<String, Int> = emptyMap(),
    val byAirline: Map<String, Int> = emptyMap(),
    val byStops: Map<Int, Int> = emptyMap()
)
