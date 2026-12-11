package com.farevoya.smm.service

import com.farevoya.smm.model.PlatformPublication
import com.farevoya.smm.model.PublicationRecord
import com.farevoya.smm.model.PublicationStatus
import com.farevoya.smm.model.PublishRequest
import com.farevoya.smm.model.SocialPlatform
import com.farevoya.smm.provider.SocialMediaPublisher
import com.farevoya.smm.repository.PublicationStore
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test

class SmmPublicationServiceTest {
    @Test
    fun `returns the stored result for a repeated idempotency key`() {
        val store = InMemoryPublicationStore()
        var calls = 0
        val publisher = FakePublisher(SocialPlatform.X) { calls++ }
        val service = SmmPublicationService(store, listOf(publisher))
        val request = PublishRequest("deal-1", setOf(SocialPlatform.X), "Deal")

        val first = service.publish(request)
        val second = service.publish(request)

        assertEquals(first, second)
        assertEquals(1, calls)
        assertEquals(PublicationStatus.PUBLISHED, first.publications.single().status)
    }

    @Test
    fun `records a provider failure without publishing other platforms being omitted`() {
        val service = SmmPublicationService(
            InMemoryPublicationStore(),
            listOf(FakePublisher(SocialPlatform.X) { throw IllegalStateException("provider down") })
        )

        val response = service.publish(PublishRequest("deal-2", setOf(SocialPlatform.X), "Deal"))

        assertEquals(PublicationStatus.FAILED, response.publications.single().status)
        assertTrue(response.publications.single().error!!.contains("provider down"))
    }

    private class FakePublisher(
        override val platform: SocialPlatform,
        private val action: () -> Unit
    ) : SocialMediaPublisher {
        override fun publish(request: PublishRequest): PlatformPublication {
            action()
            return PlatformPublication(platform, PublicationStatus.PUBLISHED, "external-1")
        }
    }

    private class InMemoryPublicationStore : PublicationStore {
        private val records = mutableMapOf<String, PublicationRecord>()

        override fun find(idempotencyKey: String): PublicationRecord? = records[idempotencyKey]

        override fun createPending(request: PublishRequest): PublicationRecord = PublicationRecord(
            request.idempotencyKey,
            request,
            PublicationStatus.PENDING,
            emptyList()
        ).also { records[request.idempotencyKey] = it }

        override fun save(record: PublicationRecord): PublicationRecord = record.also { records[it.idempotencyKey] = it }
    }
}
