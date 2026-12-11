package com.farevoya.smm.model

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.Size

enum class SocialPlatform {
    X,
    THREADS,
    INSTAGRAM
}

enum class PublicationStatus {
    PENDING,
    PUBLISHED,
    FAILED
}

data class PublishRequest(
    @field:NotBlank
    @field:Size(max = 200)
    val idempotencyKey: String,
    @field:NotEmpty
    val platforms: Set<SocialPlatform>,
    @field:NotBlank
    val text: String,
    val mediaUrl: String? = null
)

data class PlatformPublication(
    val platform: SocialPlatform,
    val status: PublicationStatus,
    val externalId: String? = null,
    val error: String? = null
)

data class PublishResponse(
    val idempotencyKey: String,
    val publications: List<PlatformPublication>
)

data class PublicationRecord(
    val idempotencyKey: String,
    val request: PublishRequest,
    val status: PublicationStatus,
    val publications: List<PlatformPublication>
)
