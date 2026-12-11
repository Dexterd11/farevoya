package com.farevoya.chat.search.service

import com.farevoya.chat.search.dto.Airline
import com.farevoya.chat.search.dto.Airport
import com.farevoya.chat.search.dto.FlightOffer
import com.farevoya.chat.search.dto.FlightSearchResponse
import com.farevoya.chat.search.dto.FlightSearchRequest
import com.farevoya.chat.search.dto.Itinerary
import com.farevoya.chat.search.dto.Money
import com.farevoya.chat.search.dto.Segment
import java.math.BigDecimal
import kotlin.test.assertContains
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import java.time.LocalDate

class SearchResponseFormatterTest {
    private val formatter = SearchResponseFormatter()

    @Test
    fun `formats route price airline duration and cached marker`() {
        val response = FlightSearchResponse(
            offers = listOf(
                FlightOffer(
                    price = Money(BigDecimal("325.00"), "USD"),
                    source = "ignav",
                    cached = true,
                    itineraries = listOf(
                        Itinerary(
                            duration = "PT6H30M",
                            segments = listOf(
                                Segment(Airport("SFO"), Airport("JFK"), Airline("DL", "Delta Air Lines"), "123")
                            )
                        )
                    )
                )
            ),
            totalOffers = 1,
            cached = true
        )

        val message = formatter.format(
            FlightSearchRequest("SFO", "JFK", LocalDate.of(2027, 10, 12), LocalDate.of(2027, 11, 12), 2, "BUSINESS"),
            response
        )

        assertContains(message, "Best options for SFO → JFK")
        assertContains(message, "12 Oct 2027 – 12 Nov 2027 · 2 passengers · Business")
        assertContains(message, "325 USD")
        assertContains(message, "6h 30m")
        assertContains(message, "View current prices")
    }

    @Test
    fun `formats empty results`() {
        assertEquals("No flight offers found. Try different dates or airports.", formatter.format(FlightSearchResponse()))
    }
}
