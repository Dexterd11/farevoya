package com.farevoya.search.service

import com.farevoya.search.dto.FlightSearchRequest
import com.farevoya.search.dto.FlightSearchResponse
import com.farevoya.search.cache.SearchResultCache
import com.farevoya.search.provider.FlightSupplierPort
import java.time.OffsetDateTime
import java.util.UUID
import org.springframework.stereotype.Service

@Service
class SearchFlightsService(
    private val supplier: FlightSupplierPort,
    private val airportSearch: AirportSearchService,
    private val requestValidator: SearchRequestValidator,
    private val resultProcessor: FlightResultProcessor,
    private val resultCache: SearchResultCache
) : SearchFlightsUseCase {
    override fun search(request: FlightSearchRequest): FlightSearchResponse {
        val validatedRequest = requestValidator.validate(request)
        val cachedResults = resultCache.get(validatedRequest)
        val isCached = cachedResults != null
        val processed = cachedResults
            ?: resultProcessor.process(airportSearch.enrich(supplier.search(validatedRequest)), validatedRequest)
                .also { resultCache.put(validatedRequest, it) }
        return FlightSearchResponse(
            searchId = UUID.randomUUID().toString(),
            offers = processed.offers.map { it.copy(cached = isCached) },
            searchedAt = OffsetDateTime.now(),
            totalOffers = processed.totalOffers,
            page = processed.page,
            pageSize = processed.pageSize,
            totalPages = processed.totalPages,
            aggregations = processed.aggregations,
            cached = isCached
        )
    }
}
