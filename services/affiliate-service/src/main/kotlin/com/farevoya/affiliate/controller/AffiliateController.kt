package com.farevoya.affiliate.controller

import com.farevoya.affiliate.model.AffiliateLinkRequest
import com.farevoya.affiliate.model.AffiliateLinkResponse
import com.farevoya.affiliate.model.AffiliateProvider
import com.farevoya.affiliate.model.AffiliateCabinClass
import com.farevoya.affiliate.service.AffiliateLinkService
import java.time.LocalDate
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/affiliate")
class AffiliateController(private val affiliateLinks: AffiliateLinkService) {
    @GetMapping("/getLink")
    fun getLink(
        @RequestParam provider: AffiliateProvider,
        @RequestParam origin: String,
        @RequestParam destination: String,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) departureDate: LocalDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) returnDate: LocalDate?,
        @RequestParam(defaultValue = "1") adults: Int,
        @RequestParam(defaultValue = "EUR") currency: String,
        @RequestParam(required = false) trackingId: String?,
        @RequestParam(defaultValue = "ECONOMY") cabinClass: AffiliateCabinClass,
        @RequestParam(defaultValue = "0") children: Int,
        @RequestParam(defaultValue = "0") infants: Int
    ): AffiliateLinkResponse = affiliateLinks.getLink(
        AffiliateLinkRequest(
            provider = provider,
            origin = origin,
            destination = destination,
            departureDate = departureDate,
            returnDate = returnDate,
            adults = adults,
            currency = currency,
            trackingId = trackingId,
            cabinClass = cabinClass,
            children = children,
            infants = infants
        )
    )
}
