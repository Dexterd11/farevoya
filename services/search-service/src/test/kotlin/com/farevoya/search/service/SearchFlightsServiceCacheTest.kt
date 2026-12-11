package com.farevoya.search.service

import com.farevoya.search.cache.SearchResultCache
import com.farevoya.search.dto.FlightSearchRequest
import com.farevoya.search.dto.SearchAggregations
import com.farevoya.search.provider.FlightSupplierPort
import java.time.LocalDate
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import kotlin.test.assertEquals

class SearchFlightsServiceCacheTest {
    private val supplier = Mockito.mock(FlightSupplierPort::class.java)
    private val airportSearch = Mockito.mock(AirportSearchService::class.java)
    private val validator = Mockito.mock(SearchRequestValidator::class.java)
    private val processor = Mockito.mock(FlightResultProcessor::class.java)
    private val cache = Mockito.mock(SearchResultCache::class.java)
    private val service = SearchFlightsService(supplier, airportSearch, validator, processor, cache)

    @Test
    fun `returns cached results without calling provider`() {
        val request = FlightSearchRequest("SFO", "JFK", LocalDate.of(2027, 1, 7))
        val cached = RankedFlightResults(
            offers = emptyList(),
            totalOffers = 0,
            aggregations = SearchAggregations()
        )
        Mockito.`when`(validator.validate(request)).thenReturn(request)
        Mockito.`when`(cache.get(request)).thenReturn(cached)
        Mockito.`when`(processor.paginate(cached, request)).thenReturn(
            ProcessedFlightResults(emptyList(), 0, 1, 20, 0, SearchAggregations())
        )

        val response = service.search(request)

        assertEquals(0, response.totalOffers)
        assertEquals(0, response.totalPages)
        assertEquals(true, response.cached)
        Mockito.verifyNoInteractions(supplier, airportSearch)
        Mockito.verify(processor).paginate(cached, request)
        Mockito.verify(cache).get(request)
        Mockito.verifyNoMoreInteractions(cache)
    }
}
