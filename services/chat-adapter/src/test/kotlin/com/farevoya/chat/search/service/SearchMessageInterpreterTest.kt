package com.farevoya.chat.search.service

import com.farevoya.chat.dto.ExtractedFacts
import com.farevoya.chat.dto.LocationDraft
import com.farevoya.chat.provider.AffiliateLinkClient
import com.farevoya.chat.provider.MessageInterpretationClient
import com.farevoya.chat.search.dto.FlightSearchResponse
import com.farevoya.chat.search.provider.FlightSearchClient
import com.farevoya.chat.search.provider.AirportValidationClient
import java.time.Duration
import java.time.LocalDate
import kotlin.test.assertContains
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test

class SearchSessionServiceTest {
    @Test
    fun `calculates missing fields and merges the next message before searching`() {
        var searches = 0
        var firstMessage = true
        val ai = MessageInterpretationClient { message ->
            if (firstMessage) {
                firstMessage = false
                ExtractedFacts(
                    origin = LocationDraft("San Francisco", "SFO"),
                    destination = LocationDraft("Manila", "MNL"),
                    departureMonth = "2027-10",
                    returnMonth = "2027-11"
                )
            } else {
                ExtractedFacts(
                    departureDate = LocalDate.of(2027, 10, 12),
                    returnDate = LocalDate.of(2027, 11, 12),
                    adults = 2,
                    cabinClass = "BUSINESS",
                    preferredAirline = "Qatar Airways"
                )
            }
        }
        val search = fakeSearch { searches++ }
        val service = SearchSessionService(SearchMessageParser(), ai, search, SearchResponseFormatter(), fakeAffiliate(), InMemorySessionStore(), alwaysValidAirports())

        val first = service.handle("telegram:1", "Find me a flight from San Francisco to Manila, October to November.")
        assertContains(first.message, "I found SFO → MNL.")
        assertContains(first.message, "number of passengers")
        assertEquals(0, searches)

        val second = service.handle("telegram:1", "12 October to 12 November, 2 passengers, business, Qatar Airways preferred.")
        assertContains(second.message, "No flight offers found")
        assertEquals(1, searches)
    }

    @Test
    fun `does not use a model supplied missing field list`() {
        val service = SearchSessionService(
            SearchMessageParser(),
            MessageInterpretationClient { ExtractedFacts(origin = LocationDraft(iataCode = "SFO"), destination = LocationDraft(iataCode = "MNL")) },
            fakeSearch(),
            SearchResponseFormatter(),
            fakeAffiliate(),
            InMemorySessionStore(),
            alwaysValidAirports()
        )

        val response = service.handle("whatsapp:1", "From San Francisco to Manila")

        assertContains(response.message, "departure and return day")
        assertContains(response.message, "cabin class")
    }

    @Test
    fun `rejects an airport that does not exist before searching`() {
        var searches = 0
        val service = SearchSessionService(
            SearchMessageParser(),
            MessageInterpretationClient {
                ExtractedFacts(
                    origin = LocationDraft(iataCode = "SFO"),
                    destination = LocationDraft(iataCode = "ZZZ"),
                    departureDate = LocalDate.of(2027, 10, 12),
                    returnDate = LocalDate.of(2027, 11, 12),
                    adults = 1,
                    cabinClass = "ECONOMY"
                )
            },
            fakeSearch { searches++ },
            SearchResponseFormatter(),
            fakeAffiliate(),
            InMemorySessionStore(),
            AirportValidationClient { it == "SFO" }
        )

        val response = service.handle("telegram:2", "search this")

        assertEquals("Airport code is not available: ZZZ", response.message)
        assertEquals(0, searches)
    }

    private fun fakeSearch(onSearch: () -> Unit = {}): FlightSearchClient = FlightSearchClient {
            onSearch()
            FlightSearchResponse()
    }

    private fun fakeAffiliate(): AffiliateLinkClient = AffiliateLinkClient("")

    private fun alwaysValidAirports(): AirportValidationClient = AirportValidationClient { true }

    private class InMemorySessionStore : SearchSessionStore {
        private val sessions = mutableMapOf<String, SearchSession>()

        override fun get(key: String): SearchSession? = sessions[key]
        override fun save(key: String, session: SearchSession, ttl: Duration) { sessions[key] = session }
        override fun delete(key: String) { sessions.remove(key) }
    }
}
