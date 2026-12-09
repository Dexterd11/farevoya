package com.farevoya.search.model

data class Airline(
    val iataCode: String,
    val name: String? = null,
    val icaoCode: String? = null,
    val alias: String? = null
)
