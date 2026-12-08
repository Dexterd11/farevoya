package com.farevoya.search.provider.ignav

import com.farevoya.search.dto.CabinClass
import com.farevoya.search.dto.FlightSearchRequest
import com.farevoya.search.model.Airline
import com.farevoya.search.model.Airport
import com.farevoya.search.model.Baggage
import com.farevoya.search.model.BaggageAllowance
import com.farevoya.search.model.FlightOffer
import com.farevoya.search.model.FlightSegment
import com.farevoya.search.model.Itinerary
import com.farevoya.search.model.Money
import com.farevoya.search.provider.FlightSupplierPort
import java.time.Duration
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient

@Component
@ConditionalOnExpression("'\${IGNAV_API_KEY:}'.trim().isNotEmpty()")
class IgnavFlightSupplierAdapter(
    @Value("\${IGNAV_BASE_URL}") baseUrl: String,
    @Value("\${IGNAV_API_KEY}") apiKey: String,
    @Value("\${IGNAV_MARKET}") private val market: String
) : FlightSupplierPort {
    private val client = RestClient.builder()
        .baseUrl(baseUrl)
        .defaultHeader("X-Api-Key", apiKey)
        .build()

    override fun search(request: FlightSearchRequest): List<FlightOffer> {
        val body = IgnavFareRequest(
            origin = request.origin,
            destination = request.destination,
            departureDate = request.departureDate.toString(),
            returnDate = request.returnDate?.toString(),
            adults = request.adults,
            cabinClass = request.cabinClass.toIgnavValue(),
            maxStops = if (request.directOnly) 0 else null,
            market = market
        )
        val path = if (request.returnDate == null) "/api/fares/one-way" else "/api/fares/round-trip"
        val response = client.post()
            .uri(path)
            .contentType(MediaType.APPLICATION_JSON)
            .body(body)
            .retrieve()
            .body(IgnavFareResponse::class.java)
            ?: return emptyList()

        return response.itineraries.map { it.toFlightOffer() }
    }

    private fun IgnavItinerary.toFlightOffer(): FlightOffer = FlightOffer(
        id = ignavId,
        price = Money(amount = price.amount.toBigDecimal(), currency = price.currency),
        itineraries = listOfNotNull(outbound, inbound).map { it.toItinerary(cabinClass.toCabinClass()) },
        validatingAirline = outbound.carrier?.let { Airline("", it) },
        baggage = bags?.let {
            Baggage(
                carryOn = it.carryOn?.let { pieces -> BaggageAllowance(pieces = pieces) },
                checked = it.checked?.let { pieces -> BaggageAllowance(pieces = pieces) }
            )
        },
        source = "ignav"
    )

    private fun IgnavLeg.toItinerary(cabinClass: CabinClass): Itinerary {
        val mappedSegments = segments.map { it.toFlightSegment(cabinClass) }
        return Itinerary(
            segments = mappedSegments,
            duration = durationMinutes?.let { minutes -> Duration.ofMinutes(minutes.toLong()) }
                ?: mappedSegments.fold(Duration.ZERO) { total, segment -> total.plus(segment.duration) }
        )
    }

    private fun IgnavSegment.toFlightSegment(cabinClass: CabinClass): FlightSegment {
        val marketingCode = marketingCarrierCode.orEmpty()
        return FlightSegment(
            departure = Airport(departureAirport),
            arrival = Airport(arrivalAirport),
            departureAt = parseTimestamp(departureTimeUtc, departureTimeLocal, departureTimezone),
            arrivalAt = parseTimestamp(arrivalTimeUtc, arrivalTimeLocal, arrivalTimezone),
            marketingAirline = Airline(marketingCode, marketingCode.takeIf { it.isNotBlank() }),
            operatingAirline = operatingCarrierName?.let { Airline(marketingCode, it) },
            flightNumber = flightNumber.orEmpty(),
            duration = Duration.ofMinutes(durationMinutes.toLong()),
            aircraft = aircraft,
            cabinClass = cabinClass
        )
    }

    private fun parseTimestamp(utc: String?, local: String, timezone: String?): OffsetDateTime =
        utc?.let(OffsetDateTime::parse)
            ?: LocalDateTime.parse(local).atZone(ZoneId.of(timezone ?: "UTC")).toOffsetDateTime()
}

private fun CabinClass.toIgnavValue(): String = name.lowercase()

private fun String.toCabinClass(): CabinClass = when (lowercase()) {
    "premium_economy" -> CabinClass.PREMIUM_ECONOMY
    "business" -> CabinClass.BUSINESS
    "first" -> CabinClass.FIRST
    else -> CabinClass.ECONOMY
}
