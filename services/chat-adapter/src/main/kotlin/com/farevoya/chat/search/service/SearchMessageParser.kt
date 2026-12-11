package com.farevoya.chat.search.service

import com.farevoya.chat.search.dto.FlightSearchRequest
import java.time.LocalDate
import java.time.format.DateTimeParseException
import org.springframework.stereotype.Component

sealed interface ParsedMessage {
    data object Help : ParsedMessage
    data class Search(val request: FlightSearchRequest) : ParsedMessage
    data class Invalid(val message: String) : ParsedMessage
}

@Component
class SearchMessageParser {
    fun parse(text: String): ParsedMessage {
        val tokens = text.trim().split(Regex("\\s+")).filter(String::isNotBlank)
        if (tokens.isEmpty()) return ParsedMessage.Invalid(USAGE)

        val command = tokens.first().lowercase().substringBefore('@')
        if (command == "/start" || command == "/help" || command == "help") return ParsedMessage.Help

        val arguments = if (command == "/search") tokens.drop(1) else tokens
        if (command.startsWith("/") && command != "/search") {
            return ParsedMessage.Invalid("Unknown command.\n\n$USAGE")
        }
        if (arguments.size !in 3..4) return ParsedMessage.Invalid(USAGE)

        val origin = arguments[0].uppercase()
        val destination = arguments[1].uppercase()
        if (!origin.matches(IATA_PATTERN) || !destination.matches(IATA_PATTERN)) {
            return ParsedMessage.Invalid("Use three-letter airport codes, for example SFO JFK.")
        }
        if (origin == destination) {
            return ParsedMessage.Invalid("Origin and destination must be different airports.")
        }

        val departureDate = parseDate(arguments[2])
            ?: return ParsedMessage.Invalid("Use dates in YYYY-MM-DD format.")
        val returnDate = arguments.getOrNull(3)?.let { parseDate(it) }
        if (arguments.size == 4 && returnDate == null) {
            return ParsedMessage.Invalid("Use dates in YYYY-MM-DD format.")
        }
        if (returnDate != null && returnDate.isBefore(departureDate)) {
            return ParsedMessage.Invalid("Return date must be on or after departure date.")
        }

        return ParsedMessage.Search(
            FlightSearchRequest(
                origin = origin,
                destination = destination,
                departureDate = departureDate,
                returnDate = returnDate
            )
        )
    }

    private fun parseDate(value: String): LocalDate? = try {
        LocalDate.parse(value)
    } catch (_: DateTimeParseException) {
        null
    }

    private companion object {
        val IATA_PATTERN = Regex("[A-Z]{3}")
        const val USAGE = "Use /search SFO JFK 2027-01-07 or /search SFO JFK 2027-01-07 2027-01-14."
    }
}
