package com.farevoya.search.service

import com.farevoya.search.dto.FlightSearchRequest
import com.farevoya.search.exception.InvalidSearchRequestException
import com.farevoya.search.repository.AirportRepository
import java.time.LocalDate
import org.springframework.stereotype.Service

@Service
class SearchRequestValidator(
    private val airportRepository: AirportRepository
) {
    fun validate(request: FlightSearchRequest): FlightSearchRequest {
        val origin = request.origin.trim().uppercase()
        val destination = request.destination.trim().uppercase()
        val codes = setOf(origin, destination)

        if (!origin.matches(IATA_PATTERN)) {
            throw InvalidSearchRequestException("origin", "Origin must be a three-letter IATA airport code")
        }
        if (!destination.matches(IATA_PATTERN)) {
            throw InvalidSearchRequestException("destination", "Destination must be a three-letter IATA airport code")
        }
        if (origin == destination) {
            throw InvalidSearchRequestException("destination", "Origin and destination must be different airports")
        }

        val missingCodes = codes - airportRepository.findExistingIataCodes(codes)
        if (missingCodes.isNotEmpty()) {
            val field = if (origin in missingCodes) "origin" else "destination"
            throw InvalidSearchRequestException(field, "Airport code is not available: ${missingCodes.joinToString()}")
        }

        if (request.departureDate.isBefore(LocalDate.now())) {
            throw InvalidSearchRequestException("departureDate", "Departure date must be today or later")
        }
        request.returnDate?.let { returnDate ->
            if (returnDate.isBefore(request.departureDate)) {
                throw InvalidSearchRequestException("returnDate", "Return date must be on or after departure date")
            }
        }
        if (request.adults !in 1..9) {
            throw InvalidSearchRequestException("adults", "Adults must be between 1 and 9")
        }
        if (request.maxStops != null && request.maxStops !in 0..9) {
            throw InvalidSearchRequestException("maxStops", "Maximum stops must be between 0 and 9")
        }
        if (request.page < 1) {
            throw InvalidSearchRequestException("page", "Page must be at least 1")
        }
        if (request.pageSize !in 1..100) {
            throw InvalidSearchRequestException("pageSize", "Page size must be between 1 and 100")
        }

        return request.copy(origin = origin, destination = destination)
    }

    private companion object {
        val IATA_PATTERN = Regex("[A-Z]{3}")
    }
}
