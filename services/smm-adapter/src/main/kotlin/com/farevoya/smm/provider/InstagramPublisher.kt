package com.farevoya.smm.provider

import com.farevoya.smm.config.SmmProperties
import com.farevoya.smm.model.PlatformPublication
import com.farevoya.smm.model.PublicationStatus
import com.farevoya.smm.model.PublishRequest
import com.farevoya.smm.model.SocialPlatform
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.util.LinkedMultiValueMap
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException

@Component
class InstagramPublisher(properties: SmmProperties) : SocialMediaPublisher {
    override val platform = SocialPlatform.INSTAGRAM
    private val configuration = properties.instagram
    private val client = RestClient.builder()
        .baseUrl(configuration.baseUrl)
        .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer ${configuration.accessToken}")
        .build()

    override fun publish(request: PublishRequest): PlatformPublication {
        if (!configuration.enabled || configuration.accessToken.isBlank() || configuration.userId.isBlank()) {
            throw SocialMediaProviderException("Instagram publishing is not configured")
        }
        val mediaUrl = request.mediaUrl?.takeIf(String::isNotBlank)
            ?: throw SocialMediaProviderException("Instagram publishing requires mediaUrl")
        return try {
            val creation = client.post()
                .uri("/${configuration.userId}/media")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(LinkedMultiValueMap<String, String>().apply {
                    add("image_url", mediaUrl)
                    add("caption", request.text)
                    add("media_type", "IMAGE")
                })
                .retrieve()
                .body(InstagramCreationResponse::class.java)
                ?.id
                ?: throw IllegalStateException("Instagram returned no creation id")

            val published = client.post()
                .uri { builder -> builder.path("/${configuration.userId}/media_publish").queryParam("creation_id", creation).build() }
                .retrieve()
                .body(InstagramPublishResponse::class.java)
                ?.id
                ?: throw IllegalStateException("Instagram returned no publication id")
            PlatformPublication(platform, PublicationStatus.PUBLISHED, published)
        } catch (exception: RestClientException) {
            throw SocialMediaProviderException("Instagram publishing failed", exception)
        }
    }

    private data class InstagramCreationResponse(val id: String? = null)
    private data class InstagramPublishResponse(val id: String? = null)
}
