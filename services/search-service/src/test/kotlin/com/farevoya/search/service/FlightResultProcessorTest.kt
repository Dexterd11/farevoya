package com.farevoya.search.service

import com.farevoya.search.dto.FlightSearchRequest
import com.farevoya.search.model.Airline
import com.farevoya.search.model.Airport
import com.farevoya.search.model.FlightOffer
import com.farevoya.search.model.FlightSegment
import com.farevoya.search.model.Itinerary
import com.farevoya.search.model.Money
import java.math.BigDecimal
import java.time.Duration
import java.time.LocalDate
import java.time.OffsetDateTime
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test

class FlightResultProcessorTest {
    private val processor = FlightResultProcessor()

    @Test
    fun `filters invalid and disallowed offers and deduplicates identical fares`() {
        val duplicate = offer("duplicate-1", 200)
        val sameFare = offer("duplicate-2", 200)
        val distinctFare = offer("flexible", 200, fareBrand = "FLEX")
        val stopover = offer("stopover", 180, stops = 1)
        val results = processor.process(
            listOf(
                duplicate,
                sameFare,
                distinctFare,
                stopover,
                offer("empty", 1, emptyItinerary = true),
                offer("negative", -1)
            ),
            request(directOnly = true)
        )

        assertEquals(listOf("duplicate-1", "flexible"), results.offers.map { it.id })
        assertEquals(2, results.totalOffers)
        assertEquals(mapOf(0 to 2), results.aggregations.byStops)
    }

    @Test
    fun `ranks by price then duration then stops`() {
        val results = processor.process(
            listOf(
                offer("slow", 100, durationMinutes = 300),
                offer("fast", 100, durationMinutes = 200),
                offer("cheap", 90, durationMinutes = 600),
                offer("same-duration-stop", 100, stops = 1, durationMinutes = 200)
            ),
            request()
        )

        assertEquals(listOf("cheap", "fast", "same-duration-stop", "slow"), results.offers.map { it.id })
    }

    @Test
    fun `paginates ranked results and aggregates the complete result set`() {
        val results = processor.process(
            listOf(
                offer("one", 100, airline = "AA", source = "ignav"),
                offer("two", 200, airline = "DL", source = "other"),
                offer("three", 300, airline = "AA", source = "ignav"),
                offer("four", 400, airline = "UA", source = "other")
            ),
            request(page = 2, pageSize = 2)
        )

        assertEquals(listOf("three", "four"), results.offers.map { it.id })
        assertEquals(4, results.totalOffers)
        assertEquals(2, results.totalPages)
        assertEquals(2, results.page)
        assertEquals(mapOf("ignav" to 2, "other" to 2), results.aggregations.bySource)
        assertEquals(mapOf("AA" to 2, "DL" to 1, "UA" to 1), results.aggregations.byAirline)
    }

    @Test
    fun `caps page beyond the last page without throwing`() {
        val results = processor.process(listOf(offer("one", 100)), request(page = 50, pageSize = 20))

        assertEquals(1, results.page)
        assertEquals(listOf("one"), results.offers.map { it.id })
    }

    private fun request(
        directOnly: Boolean = false,
        page: Int = 1,
        pageSize: Int = 20
    ) = FlightSearchRequest(
        origin = "SFO",
        destination = "JFK",
        departureDate = LocalDate.of(2027, 1, 7),
        directOnly = directOnly,
        page = page,
        pageSize = pageSize
    )

    private fun offer(
        id: String,
        amount: Int,
        stops: Int = 0,
        durationMinutes: Long = 120,
        airline: String = "DL",
        source: String = "ignav",
        fareBrand: String? = null,
        emptyItinerary: Boolean = false
    ): FlightOffer {
        if (emptyItinerary) {
            return FlightOffer(id, Money(BigDecimal.valueOf(amount.toLong()), "EUR"), listOf(Itinerary(emptyList(), Duration.ZERO)), source = source)
        }
        val airports = listOf("SFO") + (1..stops).map { "MID$it" } + "JFK"
        val segments = airports.zipWithNext().mapIndexed { index, (departure, arrival) ->
            FlightSegment(
                departure = Airport(departure),
                arrival = Airport(arrival),
                departureAt = OffsetDateTime.parse("2027-01-07T08:00:00Z").plusHours(index.toLong()),
                arrivalAt = OffsetDateTime.parse("2027-01-07T09:00:00Z").plusHours(index.toLong()),
                marketingAirline = Airline(airline, airline),
                flightNumber = "${airline}${index + 1}",
                duration = Duration.ofMinutes(60)
            )
        }
        return FlightOffer(
            id = id,
            price = Money(BigDecimal.valueOf(amount.toLong()), "EUR"),
            itineraries = listOf(Itinerary(segments, Duration.ofMinutes(durationMinutes))),
            validatingAirline = Airline(airline, airline),
            source = source,
            fareBrand = fareBrand
        )
    }
}
