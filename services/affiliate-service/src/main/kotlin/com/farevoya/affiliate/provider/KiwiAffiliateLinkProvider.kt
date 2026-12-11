package com.farevoya.affiliate.provider

import com.farevoya.affiliate.model.AffiliateLinkRequest
import com.farevoya.affiliate.model.AffiliateProvider
import java.nio.charset.StandardCharsets
import java.net.URLEncoder
import java.time.format.DateTimeFormatter
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.util.UriComponentsBuilder

@Component
class KiwiAffiliateLinkProvider(
    @Value("\${affiliate.kiwi.deep-base-url}") private val deepBaseUrl: String,
    @Value("\${affiliate.kiwi.redirect-base-url}") private val redirectBaseUrl: String,
    @Value("\${affiliate.kiwi.promo-id}") private val promoId: String,
    @Value("\${affiliate.kiwi.source-type}") private val sourceType: String,
    @Value("\${affiliate.kiwi.type}") private val linkType: String,
    @Value("\${affiliate.partner-id}") private val partnerId: String
) : AffiliateLinkProvider {
    override val provider = AffiliateProvider.KIWI

    override fun buildLink(request: AffiliateLinkRequest): String {
        val deepLink = UriComponentsBuilder
            .fromUriString(deepBaseUrl)
        .queryParam("from", request.origin)
        .queryParam("to", request.destination)
        .queryParam("departure", request.departureDate.format(DateTimeFormatter.ISO_DATE))
        .apply { request.returnDate?.let { queryParam("return", it.format(DateTimeFormatter.ISO_DATE)) } }
            .build()
            .encode()
            .toUriString()
        val encodedDeepLink = URLEncoder.encode(deepLink, StandardCharsets.UTF_8)
        val marker = buildString {
            append(partnerId)
            request.trackingId?.takeIf { it.isNotBlank() }?.let { append('.').append(it) }
        }

        return UriComponentsBuilder
            .fromUriString(redirectBaseUrl)
            .queryParam("shmarker", marker)
            .queryParam("promo_id", promoId)
            .queryParam("source_type", sourceType)
            .queryParam("type", linkType)
            .queryParam("custom_url", encodedDeepLink)
            .build(true)
            .toUriString()
    }
}
