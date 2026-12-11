package com.farevoya.affiliate.provider

import com.farevoya.affiliate.model.AffiliateLinkRequest
import com.farevoya.affiliate.model.AffiliateCabinClass
import com.farevoya.affiliate.model.AffiliateProvider
import java.time.LocalDate
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.junit.jupiter.api.Test

class AffiliateLinkProviderTest {
    private val request = AffiliateLinkRequest(
        provider = AffiliateProvider.KIWI,
        origin = "BER",
        destination = "LIS",
        departureDate = LocalDate.of(2027, 1, 7),
        returnDate = LocalDate.of(2027, 1, 14),
        adults = 2,
        currency = "EUR",
        trackingId = "winter-campaign",
        cabinClass = AffiliateCabinClass.BUSINESS,
        children = 2,
        infants = 1
    )

    @Test
    fun `builds Kiwi link with route and tracking parameters`() {
        val url = KiwiAffiliateLinkProvider(
            "https://kiwi.example/deep",
            "https://travelpayouts.example/click",
            "3791",
            "customlink",
            "click",
            "770480"
        ).buildLink(request)

        assertContains(url, "shmarker=770480.winter-campaign")
        assertContains(url, "promo_id=3791")
        assertContains(url, "source_type=customlink")
        assertContains(url, "type=click")
        assertContains(url, "custom_url=https%3A%2F%2Fkiwi.example%2Fdeep%3Ffrom%3DBER%26to%3DLIS")
    }

    @Test
    fun `builds Aviasales link with encoded parameters`() {
        val aviasalesRequest = request.copy(provider = AffiliateProvider.AVIASALES)
        val url = AviasalesAffiliateLinkProvider("https://aviasales.example/search", "770480").buildLink(aviasalesRequest)

        assertEquals(true, url.startsWith("https://aviasales.example/search/"))
        assertContains(url, "/BER0701LIS1401c221")
        assertContains(url, "marker=770480.winter-campaign")
    }

    @Test
    fun `builds Kiwi one-way link without a return date or sub id`() {
        val url = KiwiAffiliateLinkProvider(
            "https://kiwi.example/deep",
            "https://travelpayouts.example/click",
            "3791",
            "customlink",
            "click",
            "770480"
        ).buildLink(request.copy(returnDate = null, trackingId = null))

        assertContains(url, "shmarker=770480")
        assertContains(url, "custom_url=https%3A%2F%2Fkiwi.example%2Fdeep%3Ffrom%3DBER%26to%3DLIS%26departure%3D2027-01-07")
        assertEquals(false, url.contains("return%3D"))
    }

    @Test
    fun `rejects invalid Aviasales passenger counts`() {
        val provider = AviasalesAffiliateLinkProvider("https://aviasales.example/search", "770480")

        assertFailsWith<IllegalArgumentException> { provider.buildLink(request.copy(adults = 0)) }
        assertFailsWith<IllegalArgumentException> { provider.buildLink(request.copy(children = 10)) }
        assertFailsWith<IllegalArgumentException> { provider.buildLink(request.copy(infants = 10)) }
    }
}
