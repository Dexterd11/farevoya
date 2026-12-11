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
class ThreadsPublisher(properties: SmmProperties) : SocialMediaPublisher {
    override val platform = SocialPlatform.THREADS
    private val configuration = properties.threads
    private val client = RestClient.builder()
        .baseUrl(configuration.baseUrl)
        .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer ${configuration.accessToken}")
        .build()

    override fun publish(request: PublishRequest): PlatformPublication {
        if (!configuration.enabled || configuration.accessToken.isBlank() || configuration.userId.isBlank()) {
            throw SocialMediaProviderException("Threads publishing is not configured")
        }
        return try {
            val creation = client.post()
                .uri("/${configuration.userId}/threads")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(LinkedMultiValueMap<String, String>().apply {
                    add("media_type", "TEXT")
                    add("text", request.text)
                })
                .retrieve()
                .body(ThreadsCreationResponse::class.java)
                ?.id
                ?: throw IllegalStateException("Threads returned no creation id")

            val published = client.post()
                .uri { builder -> builder.path("/${configuration.userId}/threads_publish").queryParam("creation_id", creation).build() }
                .retrieve()
                .body(ThreadsPublishResponse::class.java)
                ?.id
                ?: throw IllegalStateException("Threads returned no publication id")
            PlatformPublication(platform, PublicationStatus.PUBLISHED, published)
        } catch (exception: RestClientException) {
            throw SocialMediaProviderException("Threads publishing failed", exception)
        }
    }

    private data class ThreadsCreationResponse(val id: String? = null)
    private data class ThreadsPublishResponse(val id: String? = null)
}
