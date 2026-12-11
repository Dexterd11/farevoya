package com.farevoya.smm.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("smm")
data class SmmProperties(
    val x: TextPlatformProperties = TextPlatformProperties(),
    val threads: MetaPlatformProperties = MetaPlatformProperties(),
    val instagram: MetaPlatformProperties = MetaPlatformProperties()
)

data class TextPlatformProperties(
    val enabled: Boolean = false,
    val baseUrl: String = "https://api.x.com",
    val accessToken: String = ""
)

data class MetaPlatformProperties(
    val enabled: Boolean = false,
    val baseUrl: String = "https://graph.facebook.com/v21.0",
    val accessToken: String = "",
    val userId: String = ""
)
