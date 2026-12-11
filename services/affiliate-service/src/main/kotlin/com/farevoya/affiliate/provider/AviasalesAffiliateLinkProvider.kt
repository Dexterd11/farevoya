package com.farevoya.affiliate.provider

import com.farevoya.affiliate.model.AffiliateCabinClass
import com.farevoya.affiliate.model.AffiliateLinkRequest
import com.farevoya.affiliate.model.AffiliateProvider
import java.time.format.DateTimeFormatter
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.util.UriComponentsBuilder

@Component
class AviasalesAffiliateLinkProvider(
    @Value("\${affiliate.aviasales.base-url}") private val baseUrl: String,
    @Value("\${affiliate.partner-id}") private val partnerId: String
) : AffiliateLinkProvider {
    override val provider = AffiliateProvider.AVIASALES

    override fun buildLink(request: AffiliateLinkRequest): String {
        require(request.adults in 1..9) { "Aviasales supports 1 to 9 adult passengers in a link" }
        require(request.children in 0..9) { "Aviasales supports 0 to 9 child passengers in a link" }
        require(request.infants in 0..9) { "Aviasales supports 0 to 9 infant passengers in a link" }

        val params = buildString {
            append(request.origin.uppercase())
            append(request.departureDate.format(DATE_FORMATTER))
            append(request.destination.uppercase())
            request.returnDate?.let { append(it.format(DATE_FORMATTER)) }
            append(request.cabinClass.code)
            append(request.adults)
            append(request.children)
            append(request.infants)
        }
        val marker = buildString {
            append(partnerId)
            request.trackingId?.takeIf { it.isNotBlank() }?.let { append('.').append(it) }
        }

        return UriComponentsBuilder
            .fromUriString(baseUrl)
            .pathSegment(params)
            .queryParam("marker", marker)
            .build()
            .encode()
            .toUriString()
    }

    private val AffiliateCabinClass.code: String
        get() = when (this) {
            AffiliateCabinClass.ECONOMY -> ""
            AffiliateCabinClass.BUSINESS -> "c"
            AffiliateCabinClass.PREMIUM_ECONOMY -> "w"
            AffiliateCabinClass.FIRST -> "f"
        }

    private companion object {
        val DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("ddMM")
    }
}
