package com.farevoya.search.provider.ignav

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.databind.annotation.JsonNaming
import com.fasterxml.jackson.databind.PropertyNamingStrategies

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
data class IgnavFareRequest(
    val origin: String,
    val destination: String,
    val departureDate: String,
    val returnDate: String? = null,
    val adults: Int = 1,
    val cabinClass: String = "economy",
    val maxStops: Int? = null,
    val market: String = "US"
)

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
data class IgnavFareResponse(
    val itineraries: List<IgnavItinerary> = emptyList()
)

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
data class IgnavItinerary(
    val price: IgnavPrice,
    val outbound: IgnavLeg,
    val inbound: IgnavLeg? = null,
    val cabinClass: String = "economy",
    val bags: IgnavBags? = null,
    val ignavId: String
)

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
data class IgnavPrice(
    val amount: Int,
    val currency: String,
    val status: String? = null
)

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
data class IgnavLeg(
    val carrier: String? = null,
    val durationMinutes: Int? = null,
    val segments: List<IgnavSegment> = emptyList()
)

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
data class IgnavSegment(
    val marketingCarrierCode: String? = null,
    val flightNumber: String? = null,
    val operatingCarrierName: String? = null,
    val departureAirport: String,
    val departureTimeLocal: String,
    val departureTimezone: String? = null,
    val departureTimeUtc: String? = null,
    val arrivalAirport: String,
    val arrivalTimeLocal: String,
    val arrivalTimezone: String? = null,
    val arrivalTimeUtc: String? = null,
    val durationMinutes: Int,
    val aircraft: String? = null
)

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy::class)
data class IgnavBags(
    val carryOn: Int? = null,
    val checked: Int? = null
)
