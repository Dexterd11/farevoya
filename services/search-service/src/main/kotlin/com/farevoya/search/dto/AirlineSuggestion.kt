package com.farevoya.search.dto

data class AirlineSuggestion(
    val iataCode: String,
    val icaoCode: String?,
    val name: String,
    val alias: String?
)
