package com.farevoya.search.service

import com.farevoya.search.dto.FlightSearchRequest
import com.farevoya.search.dto.SearchAggregations
import com.farevoya.search.model.FlightOffer
import org.springframework.stereotype.Service

data class RankedFlightResults(
    val offers: List<FlightOffer>,
    val totalOffers: Int,
    val aggregations: SearchAggregations
)

data class ProcessedFlightResults(
    val offers: List<FlightOffer>,
    val totalOffers: Int,
    val page: Int,
    val pageSize: Int,
    val totalPages: Int,
    val aggregations: SearchAggregations
)

@Service
class FlightResultProcessor {
    fun process(offers: List<FlightOffer>, request: FlightSearchRequest): ProcessedFlightResults =
        paginate(rank(offers, request), request)

    fun rank(offers: List<FlightOffer>, request: FlightSearchRequest): RankedFlightResults {
        val rankedOffers = offers
            .asSequence()
            .filter(::isUsable)
            .filter { request.maxStops == null || stops(it) <= request.maxStops }
            .filter { !request.directOnly || stops(it) == 0 }
            .distinctBy(::fareIdentity)
            .sortedWith(compareBy<FlightOffer> { it.price.amount }.thenBy { durationMinutes(it) }.thenBy { stops(it) })
            .toList()

        return RankedFlightResults(
            offers = rankedOffers,
            totalOffers = rankedOffers.size,
            aggregations = aggregate(rankedOffers)
        )
    }

    fun paginate(results: RankedFlightResults, request: FlightSearchRequest): ProcessedFlightResults {
        val totalOffers = results.totalOffers
        val pageSize = request.pageSize.coerceIn(1, 100)
        val totalPages = if (totalOffers == 0) 0 else (totalOffers + pageSize - 1) / pageSize
        val page = request.page.coerceAtLeast(1).coerceAtMost(totalPages.coerceAtLeast(1))
        val fromIndex = ((page - 1).toLong() * pageSize).coerceAtMost(totalOffers.toLong()).toInt()
        val toIndex = (fromIndex + pageSize).coerceAtMost(totalOffers)

        return ProcessedFlightResults(
            offers = results.offers.subList(fromIndex, toIndex),
            totalOffers = totalOffers,
            page = page,
            pageSize = pageSize,
            totalPages = totalPages,
            aggregations = results.aggregations
        )
    }

    private fun isUsable(offer: FlightOffer): Boolean =
        offer.price.amount.signum() >= 0 &&
            offer.itineraries.isNotEmpty() &&
            offer.itineraries.all { it.segments.isNotEmpty() }

    private fun fareIdentity(offer: FlightOffer): String = buildString {
        append(offer.itineraries.joinToString("|") { itinerary ->
            "${itinerary.duration}|${itinerary.segments.joinToString(">") { segment ->
                listOf(
                    segment.departure.iataCode,
                    segment.arrival.iataCode,
                    segment.departureAt,
                    segment.arrivalAt,
                    segment.marketingAirline.iataCode,
                    segment.flightNumber
                ).joinToString(":")
            }}"
        })
        append("|${offer.price.amount}|${offer.price.currency}|${offer.validatingAirline?.iataCode}")
        append("|${offer.baggage}|${offer.fareBrand}|${offer.bookingUrl}")
    }

    private fun durationMinutes(offer: FlightOffer): Long =
        offer.itineraries.sumOf { it.duration.toMinutes() }

    private fun stops(offer: FlightOffer): Int =
        offer.itineraries.sumOf { (it.segments.size - 1).coerceAtLeast(0) }

    private fun aggregate(offers: List<FlightOffer>): SearchAggregations = SearchAggregations(
        bySource = offers.groupingBy { it.source }.eachCount().toSortedMap(),
        byAirline = offers.groupingBy {
            it.validatingAirline?.iataCode
                ?: it.itineraries.firstOrNull()?.segments?.firstOrNull()?.marketingAirline?.iataCode
                ?: "UNKNOWN"
        }.eachCount().toSortedMap(),
        byStops = offers.groupingBy(::stops).eachCount().toSortedMap()
    )
}
