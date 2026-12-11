package com.farevoya.affiliate.model

import java.time.LocalDate

data class AffiliateLinkRequest(
    val provider: AffiliateProvider,
    val origin: String,
    val destination: String,
    val departureDate: LocalDate,
    val returnDate: LocalDate? = null,
    val adults: Int = 1,
    val currency: String = "EUR",
    val trackingId: String? = null,
    val cabinClass: AffiliateCabinClass = AffiliateCabinClass.ECONOMY,
    val children: Int = 0,
    val infants: Int = 0
)

enum class AffiliateCabinClass {
    ECONOMY,
    BUSINESS,
    PREMIUM_ECONOMY,
    FIRST
}
