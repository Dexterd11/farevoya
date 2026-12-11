package com.farevoya.chat.dto

import com.fasterxml.jackson.annotation.JsonIgnoreProperties

@JsonIgnoreProperties(ignoreUnknown = true)
data class AffiliateLinkResponse(
    val provider: String,
    val url: String
)

data class BookingLink(
    val provider: String,
    val label: String,
    val url: String
)
