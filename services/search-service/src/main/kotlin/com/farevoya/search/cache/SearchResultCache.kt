package com.farevoya.search.cache

import com.fasterxml.jackson.databind.ObjectMapper
import com.farevoya.search.dto.FlightSearchRequest
import com.farevoya.search.service.ProcessedFlightResults
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.time.Duration
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Component

@Component
class SearchResultCache(
    private val redis: StringRedisTemplate,
    private val objectMapper: ObjectMapper,
    @Value("\${search-cache.ttl:PT5M}") private val ttl: Duration
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    fun get(request: FlightSearchRequest): ProcessedFlightResults? = runCatching {
        redis.opsForValue().get(key(request))?.let { objectMapper.readValue(it, ProcessedFlightResults::class.java) }
    }.onFailure { logger.warn("Search cache read failed", it) }.getOrNull()

    fun put(request: FlightSearchRequest, results: ProcessedFlightResults) {
        runCatching {
            redis.opsForValue().set(key(request), objectMapper.writeValueAsString(results), ttl)
        }.onFailure { logger.warn("Search cache write failed", it) }
    }

    private fun key(request: FlightSearchRequest): String {
        val canonical = listOf(
            request.origin,
            request.destination,
            request.departureDate,
            request.returnDate,
            request.adults,
            request.cabinClass,
            request.currency,
            request.directOnly,
            request.maxStops,
            request.page,
            request.pageSize
        ).joinToString("|")
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(canonical.toByteArray(StandardCharsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        return "farevoya:search:v1:$digest"
    }
}
