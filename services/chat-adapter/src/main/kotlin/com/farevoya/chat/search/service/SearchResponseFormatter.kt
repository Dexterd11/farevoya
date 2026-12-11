package com.farevoya.chat.search.service

import com.farevoya.chat.search.dto.FlightOffer
import com.farevoya.chat.search.dto.FlightSearchResponse
import org.springframework.stereotype.Component

@Component
class SearchResponseFormatter {
    fun help(): String = "Search flights with:\n/search SFO JFK 2027-01-07\n/search SFO JFK 2027-01-07 2027-01-14"

    fun format(response: FlightSearchResponse): String {
        if (response.offers.isEmpty()) return "No flight offers found. Try different dates or airports."

        val header = "Found ${response.totalOffers} flight option${if (response.totalOffers == 1) "" else "s"}."
        val offers = response.offers.take(5).mapIndexed { index, offer -> formatOffer(index + 1, offer) }
        val suffix = if (response.cached) "\n\nThese prices came from the recent search cache." else ""
        return (listOf(header) + offers).joinToString("\n") + suffix
    }

    private fun formatOffer(index: Int, offer: FlightOffer): String {
        val itinerary = offer.itineraries.firstOrNull()
        val first = itinerary?.segments?.firstOrNull()
        val last = itinerary?.segments?.lastOrNull()
        val route = if (first != null && last != null) "${first.departure.iataCode} -> ${last.arrival.iataCode}" else "Route unavailable"
        val airline = first?.marketingAirline?.name ?: first?.marketingAirline?.iataCode ?: "Airline unavailable"
        val cached = if (offer.cached) "; cached" else ""
        return "$index. $route; ${offer.price.amount.stripTrailingZeros().toPlainString()} ${offer.price.currency}; $airline; ${formatDuration(itinerary?.duration)}; provider ${offer.provider}$cached"
    }

    private fun formatDuration(value: String?): String {
        if (value.isNullOrBlank()) return "duration unavailable"
        val match = Regex("PT(?:(\\d+)H)?(?:(\\d+)M)?").matchEntire(value) ?: return value
        val hours = match.groupValues[1].takeIf(String::isNotBlank)?.let { "${it}h" } ?: ""
        val minutes = match.groupValues[2].takeIf(String::isNotBlank)?.let { "${it}m" } ?: ""
        return listOf(hours, minutes).filter(String::isNotBlank).joinToString(" ").ifBlank { value }
    }
}
