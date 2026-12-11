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
import java.time.Instant
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.http.client.JdkClientHttpRequestFactory
import org.springframework.stereotype.Component
import org.springframework.web.client.ResourceAccessException
import org.springframework.web.client.RestClientResponseException
import org.springframework.web.client.RestClient

@Component
class IgnavFlightSupplierAdapter(
    @Value("\${IGNAV_BASE_URL}") private val baseUrl: String,
    @Value("\${IGNAV_API_KEY}") private val apiKey: String,
    @Value("\${IGNAV_MARKET}") private val market: String,
    @Value("\${ignav.connect-timeout:PT2S}") private val connectTimeout: Duration = Duration.ofSeconds(2),
    @Value("\${ignav.read-timeout:PT8S}") private val readTimeout: Duration = Duration.ofSeconds(8),
    @Value("\${ignav.max-attempts:3}") private val maxAttempts: Int = 3,
    @Value("\${ignav.retry-backoff:PT0.2S}") private val retryBackoff: Duration = Duration.ofMillis(200),
    @Value("\${ignav.requests-per-second:5}") requestsPerSecond: Int = 5,
    @Value("\${ignav.total-timeout:PT10S}") private val totalTimeout: Duration = Duration.ofSeconds(10)
) : FlightSupplierPort {
    private val rateLimiter = ProviderRateLimiter(requestsPerSecond)

    override fun search(request: FlightSearchRequest): List<FlightOffer> {
        val body = IgnavFareRequest(
            origin = request.origin,
            destination = request.destination,
            departureDate = request.departureDate.toString(),
            returnDate = request.returnDate?.toString(),
            adults = request.adults,
            cabinClass = request.cabinClass.toIgnavValue(),
            maxStops = request.maxStops ?: if (request.directOnly) 0 else null,
            market = market
        )
        val path = if (request.returnDate == null) "/api/fares/one-way" else "/api/fares/round-trip"
        val response = executeWithRetry { attemptTimeout ->
            RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("X-Api-Key", apiKey)
                .requestFactory(JdkClientHttpRequestFactory(java.net.http.HttpClient.newBuilder().connectTimeout(connectTimeout.coerceAtMost(attemptTimeout)).build()).also { it.setReadTimeout(attemptTimeout) })
                .build()
                .post()
                .uri(path)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(IgnavFareResponse::class.java)
        }
            ?: return emptyList()

        return response.itineraries.map { it.toFlightOffer() }
    }

    private fun <T> executeWithRetry(block: (Duration) -> T): T {
        val deadline = System.nanoTime() + totalTimeout.toNanos()
        var attempt = 1
        while (true) {
            val remainingNanos = deadline - System.nanoTime()
            if (remainingNanos <= 0) throw ResourceAccessException("Ignav search deadline exceeded")
            rateLimiter.acquire(remainingNanos)
            try {
                val attemptTimeout = Duration.ofNanos(minOf(remainingNanos, readTimeout.toNanos()))
                return block(attemptTimeout)
            } catch (exception: Exception) {
                if (attempt >= maxAttempts || !isTransient(exception)) throw exception
                val remainingAfterAttempt = deadline - System.nanoTime()
                val delay = retryDelay(exception, attempt)
                if (delay.toNanos() >= remainingAfterAttempt) throw exception
                Thread.sleep(delay.toMillis(), (delay.toNanos() % 1_000_000L).toInt())
                attempt++
            }
        }
    }

    private fun retryDelay(exception: Exception, attempt: Int): Duration {
        if (exception is RestClientResponseException && exception.statusCode.value() == 429) {
            val retryAfter = exception.responseHeaders?.getFirst("Retry-After")
            retryAfter?.toLongOrNull()?.let { return Duration.ofSeconds(it.coerceAtLeast(0)) }
            retryAfter?.let {
                runCatching {
                    return Duration.between(Instant.now(), ZonedDateTime.parse(it, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant()).coerceAtLeast(Duration.ZERO)
                }
            }
        }
        return retryBackoff.multipliedBy(1L shl (attempt - 1))
    }

    private fun isTransient(exception: Exception): Boolean = when (exception) {
        is ResourceAccessException -> true
        is RestClientResponseException -> exception.statusCode.value() == 429 || exception.statusCode.is5xxServerError
        else -> false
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
        source = "ignav",
        provider = "ignav"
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

private class ProviderRateLimiter(requestsPerSecond: Int) {
    private val intervalNanos = if (requestsPerSecond > 0) 1_000_000_000L / requestsPerSecond else 0L
    private var nextRequestNanos = 0L

    @Synchronized
    fun acquire(maxWaitNanos: Long) {
        if (intervalNanos == 0L) return
        val now = System.nanoTime()
        val waitNanos = nextRequestNanos - now
        if (waitNanos > 0) {
            if (waitNanos > maxWaitNanos) throw ResourceAccessException("Ignav rate limit wait exceeded search deadline")
            Thread.sleep(waitNanos / 1_000_000L, (waitNanos % 1_000_000L).toInt())
        }
        nextRequestNanos = maxOf(System.nanoTime(), nextRequestNanos) + intervalNanos
    }
}

private fun CabinClass.toIgnavValue(): String = name.lowercase()

private fun String.toCabinClass(): CabinClass = when (lowercase()) {
    "premium_economy" -> CabinClass.PREMIUM_ECONOMY
    "business" -> CabinClass.BUSINESS
    "first" -> CabinClass.FIRST
    else -> CabinClass.ECONOMY
}
