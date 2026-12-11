package com.farevoya.chat.search.dto

data class AirportSuggestion(
    val iataCode: String,
    val name: String,
    val municipality: String? = null,
    val countryCode: String? = null
)
