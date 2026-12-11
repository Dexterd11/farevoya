package com.farevoya.smm.service

import com.farevoya.smm.model.PlatformPublication
import com.farevoya.smm.model.PublicationRecord
import com.farevoya.smm.model.PublicationStatus
import com.farevoya.smm.model.PublishRequest
import com.farevoya.smm.model.PublishResponse
import com.farevoya.smm.provider.SocialMediaPublisher
import com.farevoya.smm.repository.PublicationStore
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service

@Service
class SmmPublicationService(
    private val store: PublicationStore,
    publishers: List<SocialMediaPublisher>
) {
    private val publishersByPlatform = publishers.associateBy { it.platform }

    @Transactional
    fun publish(request: PublishRequest): PublishResponse {
        validate(request)
        store.find(request.idempotencyKey)?.let { return it.toResponse() }

        val pending = store.createPending(request)
        val publications = request.platforms.sortedBy { it.name }.map { platform ->
            val publisher = publishersByPlatform[platform]
            if (publisher == null) {
                PlatformPublication(platform, PublicationStatus.FAILED, error = "Platform is not configured")
            } else {
                runCatching { publisher.publish(request) }
                    .getOrElse { PlatformPublication(platform, PublicationStatus.FAILED, error = it.message ?: "Publishing failed") }
            }
        }
        val status = if (publications.all { it.status == PublicationStatus.PUBLISHED }) {
            PublicationStatus.PUBLISHED
        } else {
            PublicationStatus.FAILED
        }
        return store.save(pending.copy(status = status, publications = publications)).toResponse()
    }

    private fun validate(request: PublishRequest) {
        require(request.idempotencyKey.isNotBlank()) { "idempotencyKey must not be blank" }
        require(request.idempotencyKey.length <= 200) { "idempotencyKey must be at most 200 characters" }
        require(request.text.isNotBlank()) { "text must not be blank" }
        require(request.platforms.isNotEmpty()) { "platforms must not be empty" }
    }

    private fun PublicationRecord.toResponse() = PublishResponse(idempotencyKey, publications)
}
