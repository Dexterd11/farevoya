package com.farevoya.affiliate.service

import com.farevoya.affiliate.model.AffiliateLinkRequest
import com.farevoya.affiliate.model.AffiliateLinkResponse
import com.farevoya.affiliate.model.AffiliateProvider
import com.farevoya.affiliate.provider.AffiliateLinkProvider
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.junit.jupiter.api.Test

class AffiliateLinkServiceTest {
    private val request = AffiliateLinkRequest(
        provider = AffiliateProvider.KIWI,
        origin = "BER",
        destination = "LIS",
        departureDate = LocalDate.of(2027, 1, 7)
    )

    @Test
    fun `delegates link creation to the selected provider`() {
        val provider = FakeProvider(AffiliateProvider.KIWI, "https://kiwi.example/link")
        val service = AffiliateLinkService(listOf(provider))

        assertEquals(AffiliateLinkResponse(AffiliateProvider.KIWI, "https://kiwi.example/link"), service.getLink(request))
        assertEquals(request, provider.receivedRequest)
    }

    @Test
    fun `fails when the requested provider is not configured`() {
        val service = AffiliateLinkService(emptyList())

        val exception = assertFailsWith<IllegalStateException> { service.getLink(request) }

        assertEquals("Affiliate provider is not configured: KIWI", exception.message)
    }

    private class FakeProvider(
        override val provider: AffiliateProvider,
        private val link: String
    ) : AffiliateLinkProvider {
        var receivedRequest: AffiliateLinkRequest? = null

        override fun buildLink(request: AffiliateLinkRequest): String {
            receivedRequest = request
            return link
        }
    }
}
