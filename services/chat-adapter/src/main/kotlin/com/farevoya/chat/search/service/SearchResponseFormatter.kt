package com.farevoya.chat.search.service

import com.farevoya.chat.search.dto.FlightOffer
import com.farevoya.chat.search.dto.FlightSearchRequest
import com.farevoya.chat.search.dto.FlightSearchResponse
import org.springframework.stereotype.Component
import java.time.Duration
import java.time.format.DateTimeFormatter
import java.util.Locale

@Component
class SearchResponseFormatter {
    fun help(): String = "Search flights with:\n/search SFO JFK 2027-01-07\n/search SFO JFK 2027-01-07 2027-01-14"

    fun format(request: FlightSearchRequest, response: FlightSearchResponse): String {
        if (response.offers.isEmpty()) return "No flight offers found. Try different dates or airports."

        val route = "${request.origin} → ${request.destination}"
        val dates = "${formatDate(request.departureDate)} – ${formatDate(request.returnDate!!)}"
        val details = "$dates · ${request.adults} passenger${if (request.adults == 1) "" else "s"} · ${displayCabin(request.cabinClass)}"
        val price = bestPrice(response.offers)
        val fastest = fastest(response.offers)
        val value = bestValue(response.offers)
        val sections = listOfNotNull(
            price?.let { "1. Best price\n${formatOffer(it)}" },
            fastest?.let { "2. Fastest\n${formatOffer(it)}" },
            value?.let { "3. Best value\n${formatOffer(it)}" }
        )
        return "Best options for $route\n$details\n\n${sections.joinToString("\n\n")}\n\n[ View current prices ] [ Refine search ] [ New search ]"
    }

    fun format(response: FlightSearchResponse): String = if (response.offers.isEmpty()) {
        "No flight offers found. Try different dates or airports."
    } else {
        "Found ${response.totalOffers} flight option${if (response.totalOffers == 1) "" else "s"}."
    }

    private fun formatOffer(offer: FlightOffer): String {
        val itinerary = offer.itineraries.firstOrNull()
        return "${formatMoney(offer)} · ${stops(offer)} stop${if (stops(offer) == 1) "" else "s"} · ${formatDuration(itinerary?.duration)}"
    }

    private fun formatDuration(value: String?): String {
        if (value.isNullOrBlank()) return "duration unavailable"
        val match = Regex("PT(?:(\\d+)H)?(?:(\\d+)M)?").matchEntire(value) ?: return value
        val hours = match.groupValues[1].takeIf(String::isNotBlank)?.let { "${it}h" } ?: ""
        val minutes = match.groupValues[2].takeIf(String::isNotBlank)?.let { "${it}m" } ?: ""
        return listOf(hours, minutes).filter(String::isNotBlank).joinToString(" ").ifBlank { value }
    }

    private fun bestPrice(offers: List<FlightOffer>): FlightOffer? = offers.minWithOrNull(compareBy({ it.price.amount }, { durationMinutes(it) }, { stops(it) }))

    private fun fastest(offers: List<FlightOffer>): FlightOffer? = offers.minWithOrNull(compareBy({ durationMinutes(it) }, { it.price.amount }, { stops(it) }))

    private fun bestValue(offers: List<FlightOffer>): FlightOffer? {
        val byPrice = offers.sortedWith(compareBy<FlightOffer>({ it.price.amount }, { durationMinutes(it) }))
        val byDuration = offers.sortedWith(compareBy<FlightOffer>({ durationMinutes(it) }, { it.price.amount }))
        val priceRanks = byPrice.withIndex().associate { it.value to it.index }
        val durationRanks = byDuration.withIndex().associate { it.value to it.index }
        return offers.minWithOrNull(compareBy<FlightOffer>({ (priceRanks[it] ?: 0) + (durationRanks[it] ?: 0) }, { it.price.amount }, { durationMinutes(it) }))
    }

    private fun stops(offer: FlightOffer): Int = offer.itineraries.sumOf { (it.segments.size - 1).coerceAtLeast(0) }

    private fun durationMinutes(offer: FlightOffer): Long = offer.itineraries.sumOf {
        runCatching { Duration.parse(it.duration).toMinutes() }.getOrDefault(Long.MAX_VALUE / 2)
    }

    private fun formatMoney(offer: FlightOffer): String {
        val amount = offer.price.amount.stripTrailingZeros().toPlainString()
        return if (offer.price.currency == "EUR") "€$amount" else "$amount ${offer.price.currency}"
    }

    private fun formatDate(date: java.time.LocalDate): String = date.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH))

    private fun displayCabin(value: String): String = value.lowercase(Locale.ENGLISH).split('_').joinToString(" ") { it.replaceFirstChar(Char::uppercase) }
}
