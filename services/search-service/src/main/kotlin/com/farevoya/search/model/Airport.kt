package com.farevoya.search.model

data class Airport(
    val iataCode: String,
    val name: String? = null,
    val city: String? = null,
    val countryCode: String? = null,
    val terminal: String? = null
)
