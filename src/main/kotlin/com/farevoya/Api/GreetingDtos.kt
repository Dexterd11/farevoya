package com.farevoya.Api

import jakarta.validation.constraints.NotBlank

data class CreateGreetingRequest(
    @field:NotBlank
    val message: String
)

data class GreetingResponse(
    val id: Long,
    val message: String
)
