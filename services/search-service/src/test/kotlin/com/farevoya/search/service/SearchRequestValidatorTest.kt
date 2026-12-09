package com.farevoya.search.service

import com.farevoya.search.dto.CabinClass
import com.farevoya.search.dto.FlightSearchRequest
import com.farevoya.search.exception.InvalidSearchRequestException
import com.farevoya.search.repository.AirportRepository
import java.time.LocalDate
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.Mockito
import kotlin.test.assertEquals

class SearchRequestValidatorTest {
    private val airportRepository = Mockito.mock(AirportRepository::class.java)
    private val validator = SearchRequestValidator(airportRepository)
    private val tomorrow = LocalDate.now().plusDays(1)

    @Test
    fun `normalizes airport codes and accepts a boundary request`() {
        Mockito.`when`(airportRepository.findExistingIataCodes(setOf("SFO", "JFK")))
            .thenReturn(setOf("SFO", "JFK"))

        val result = validator.validate(request(origin = " sfo ", destination = "jfk", adults = 9))

        assertEquals("SFO", result.origin)
        assertEquals("JFK", result.destination)
        assertEquals(9, result.adults)
    }

    @Test
    fun `accepts today and same day return`() {
        Mockito.`when`(airportRepository.findExistingIataCodes(setOf("SFO", "JFK")))
            .thenReturn(setOf("SFO", "JFK"))

        val result = validator.validate(
            request(
                departureDate = LocalDate.now(),
                returnDate = LocalDate.now()
            )
        )

        assertEquals(LocalDate.now(), result.departureDate)
    }

    @Test
    fun `rejects malformed or equal airport codes before repository lookup`() {
        assertThrows<InvalidSearchRequestException> {
            validator.validate(request(origin = "SF", destination = "JFK"))
        }
        assertThrows<InvalidSearchRequestException> {
            validator.validate(request(origin = "SFO", destination = "SFO"))
        }

        Mockito.verifyNoInteractions(airportRepository)
    }

    @Test
    fun `rejects an unavailable airport`() {
        Mockito.`when`(airportRepository.findExistingIataCodes(setOf("SFO", "JFK")))
            .thenReturn(setOf("SFO"))

        val exception = assertThrows<InvalidSearchRequestException> {
            validator.validate(request())
        }

        assertEquals("destination", exception.field)
    }

    @Test
    fun `rejects dates outside the allowed range`() {
        Mockito.`when`(airportRepository.findExistingIataCodes(setOf("SFO", "JFK")))
            .thenReturn(setOf("SFO", "JFK"))

        assertThrows<InvalidSearchRequestException> {
            validator.validate(request(departureDate = LocalDate.now().minusDays(1)))
        }
        assertThrows<InvalidSearchRequestException> {
            validator.validate(request(returnDate = tomorrow.minusDays(1)))
        }
    }

    @Test
    fun `rejects passenger counts outside the supported range`() {
        Mockito.`when`(airportRepository.findExistingIataCodes(setOf("SFO", "JFK")))
            .thenReturn(setOf("SFO", "JFK"))

        assertThrows<InvalidSearchRequestException> { validator.validate(request(adults = 0)) }
        assertThrows<InvalidSearchRequestException> { validator.validate(request(adults = 10)) }
    }

    @Test
    fun `rejects invalid result processing options`() {
        Mockito.`when`(airportRepository.findExistingIataCodes(setOf("SFO", "JFK")))
            .thenReturn(setOf("SFO", "JFK"))

        assertThrows<InvalidSearchRequestException> { validator.validate(request().copy(maxStops = -1)) }
        assertThrows<InvalidSearchRequestException> { validator.validate(request().copy(maxStops = 10)) }
        assertThrows<InvalidSearchRequestException> { validator.validate(request().copy(page = 0)) }
        assertThrows<InvalidSearchRequestException> { validator.validate(request().copy(pageSize = 101)) }
    }

    private fun request(
        origin: String = "SFO",
        destination: String = "JFK",
        departureDate: LocalDate = tomorrow,
        returnDate: LocalDate? = null,
        adults: Int = 1
    ) = FlightSearchRequest(
        origin = origin,
        destination = destination,
        departureDate = departureDate,
        returnDate = returnDate,
        adults = adults,
        cabinClass = CabinClass.ECONOMY
    )
}
