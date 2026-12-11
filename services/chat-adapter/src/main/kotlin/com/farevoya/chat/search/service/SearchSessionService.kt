package com.farevoya.chat.search.service

import com.farevoya.chat.dto.BookingLink
import com.farevoya.chat.provider.AffiliateLinkClient
import com.farevoya.chat.provider.AiServiceUnavailableException
import com.farevoya.chat.provider.MessageInterpretationClient
import com.farevoya.chat.search.dto.FlightSearchRequest
import com.farevoya.chat.search.provider.AirportValidationClient
import com.farevoya.chat.search.provider.AirportValidationUnavailableException
import com.farevoya.chat.search.provider.FlightSearchClient
import com.farevoya.chat.search.provider.SearchServiceUnavailableException
import java.time.Clock
import java.time.Duration
import java.time.LocalDate
import org.springframework.stereotype.Service

data class SearchInteraction(
    val message: String,
    val affiliateLinks: List<BookingLink> = emptyList()
)

@Service
class SearchSessionService(
    private val parser: SearchMessageParser,
    private val ai: MessageInterpretationClient,
    private val searchService: FlightSearchClient,
    private val formatter: SearchResponseFormatter,
    private val affiliateLinks: AffiliateLinkClient,
    private val sessions: SearchSessionStore,
    private val airportValidation: AirportValidationClient
) {
    private val clock: Clock = Clock.systemUTC()

    fun handle(sessionKey: String, text: String): SearchInteraction {
        val deterministic = parser.parse(text)
        if (deterministic is ParsedMessage.Help) return SearchInteraction(formatter.help())
        if (text.trim().startsWith("/")) return handleDeterministic(deterministic)

        val facts = try {
            ai.interpret(text)
        } catch (_: AiServiceUnavailableException) {
            return SearchInteraction("I cannot interpret that request right now. Please try again shortly.")
        }
        val session = currentSession(sessionKey).merge(facts)
        val validation = validate(session)
        if (validation is Validation.Missing) {
            sessions.save(sessionKey, session, SESSION_TTL)
            return SearchInteraction(missingQuestion(session, validation.fields))
        }
        if (validation is Validation.Invalid) return SearchInteraction(validation.message)

        val request = (validation as Validation.Ready).request
        return executeAfterAirportValidation(sessionKey, request)
    }

    private fun handleDeterministic(parsed: ParsedMessage): SearchInteraction = when (parsed) {
        ParsedMessage.Help -> SearchInteraction(formatter.help())
        is ParsedMessage.Invalid -> SearchInteraction(parsed.message)
        is ParsedMessage.Search -> executeAfterAirportValidation(null, parsed.request)
    }

    private fun executeAfterAirportValidation(sessionKey: String?, request: FlightSearchRequest): SearchInteraction = try {
        validateAirports(request)
        execute(sessionKey, request)
    } catch (exception: InvalidAirportException) {
        SearchInteraction(exception.message ?: "The airport code is not available.")
    } catch (_: AirportValidationUnavailableException) {
        SearchInteraction("Airport validation is temporarily unavailable. Please try again shortly.")
    }

    private fun execute(sessionKey: String?, request: FlightSearchRequest): SearchInteraction {
        return try {
            val result = searchService.search(request)
            val links = if (result.offers.isEmpty()) emptyList() else affiliateLinks.links(request)
            sessionKey?.let(sessions::delete)
            SearchInteraction(formatter.format(request, result), links)
        } catch (_: SearchServiceUnavailableException) {
            SearchInteraction("Flight search is temporarily unavailable. Please try again shortly.")
        }
    }

    private fun currentSession(key: String): SearchSession {
        return sessions.get(key) ?: SearchSession()
    }

    private fun validateAirports(request: FlightSearchRequest) {
        val invalid = listOf(request.origin, request.destination).filterNot(airportValidation::exists)
        if (invalid.isNotEmpty()) {
            throw InvalidAirportException(invalid)
        }
    }

    private fun validate(session: SearchSession): Validation {
        val missing = linkedSetOf<String>()
        if (!isIata(session.origin)) missing += "origin"
        if (!isIata(session.destination)) missing += "destination"
        if (session.departureDate == null) missing += "departureDate"
        if (session.returnDate == null) missing += "returnDate"
        if (session.adults == null) missing += "adults"
        if (session.cabinClass == null) missing += "cabinClass"
        if (missing.isNotEmpty()) return Validation.Missing(missing)

        val request = requireNotNull(session.requestOrNull())
        if (request.origin == request.destination) return Validation.Invalid("Origin and destination must be different airports.")
        if (request.departureDate.isBefore(LocalDate.now(clock))) return Validation.Invalid("Departure date must be today or later.")
        if (request.returnDate!!.isBefore(request.departureDate)) return Validation.Invalid("Return date must be on or after departure date.")
        if (request.adults !in 1..9) return Validation.Invalid("Number of adult passengers must be between 1 and 9.")
        if (request.cabinClass !in CABIN_CLASSES) return Validation.Invalid("Cabin class must be Economy, Premium Economy, Business, or First.")
        return Validation.Ready(request.copy(cabinClass = request.cabinClass.uppercase()))
    }

    private fun missingQuestion(session: SearchSession, fields: Set<String>): String = buildString {
        if (isIata(session.origin) && isIata(session.destination)) {
            append("I found ${session.origin} → ${session.destination}.\n\n")
        } else {
            append("Please specify your flight details.\n\n")
        }
        append("Please specify:\n")
        if ("origin" in fields) append("• origin airport;\n")
        if ("destination" in fields) append("• destination airport;\n")
        if ("departureDate" in fields || "returnDate" in fields) append("• departure and return day;\n")
        if ("adults" in fields) append("• number of passengers;\n")
        if ("cabinClass" in fields) append("• cabin class: Economy, Premium Economy, Business, or First;\n")
        append("Preferred airline, if any, is optional.")
    }

    private fun isIata(value: String?): Boolean = value != null && value.matches(IATA_PATTERN)

    private sealed interface Validation {
        data class Missing(val fields: Set<String>) : Validation
        data class Invalid(val message: String) : Validation
        data class Ready(val request: FlightSearchRequest) : Validation
    }

    private class InvalidAirportException(codes: List<String>) : RuntimeException(
        "Airport code is not available: ${codes.joinToString()}"
    )

    private companion object {
        val SESSION_TTL: Duration = Duration.ofMinutes(30)
        val IATA_PATTERN = Regex("[A-Z]{3}")
        val CABIN_CLASSES = setOf("ECONOMY", "PREMIUM_ECONOMY", "BUSINESS", "FIRST")
    }
}
