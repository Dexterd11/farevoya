package com.farevoya.smm.provider

import com.farevoya.smm.config.SmmProperties
import com.farevoya.smm.model.PlatformPublication
import com.farevoya.smm.model.PublicationStatus
import com.farevoya.smm.model.PublishRequest
import com.farevoya.smm.model.SocialPlatform
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException

@Component
class XPublisher(properties: SmmProperties) : SocialMediaPublisher {
    override val platform = SocialPlatform.X
    private val configuration = properties.x
    private val client = RestClient.builder()
        .baseUrl(configuration.baseUrl)
        .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer ${configuration.accessToken}")
        .build()

    override fun publish(request: PublishRequest): PlatformPublication {
        if (!configuration.enabled || configuration.accessToken.isBlank()) {
            throw SocialMediaProviderException("X publishing is not configured")
        }
        return try {
            val response = client.post()
                .uri("/2/tweets")
                .contentType(MediaType.APPLICATION_JSON)
                .body(mapOf("text" to request.text))
                .retrieve()
                .body(XResponse::class.java)
                ?: throw IllegalStateException("X returned an empty response")
            PlatformPublication(
                platform,
                PublicationStatus.PUBLISHED,
                response.data?.id ?: throw IllegalStateException("X returned no publication id")
            )
        } catch (exception: RestClientException) {
            throw SocialMediaProviderException("X publishing failed", exception)
        }
    }

    private data class XResponse(val data: XData? = null)
    private data class XData(val id: String? = null)
}
