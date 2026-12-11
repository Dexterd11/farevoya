package com.farevoya.smm.provider

import com.farevoya.smm.model.PlatformPublication
import com.farevoya.smm.model.PublishRequest
import com.farevoya.smm.model.SocialPlatform

interface SocialMediaPublisher {
    val platform: SocialPlatform
    fun publish(request: PublishRequest): PlatformPublication
}

class SocialMediaProviderException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)
