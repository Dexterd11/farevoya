package com.farevoya.chat.provider

import com.farevoya.chat.search.dto.FlightSearchRequest
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.nio.charset.StandardCharsets
import java.time.LocalDate
import kotlin.test.assertContains
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test

class AffiliateLinkClientTest {
    @Test
    fun `requests links for both affiliate providers`() {
        val paths = mutableListOf<String>()
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/api/v1/affiliate/getLink") { exchange ->
            paths += exchange.requestURI.query
            val provider = exchange.requestURI.query.split('&')
                .first { it.startsWith("provider=") }
                .substringAfter('=')
            val response = "{\"provider\":\"$provider\",\"url\":\"https://$provider.example\"}"
                .toByteArray(StandardCharsets.UTF_8)
            exchange.responseHeaders.add("Content-Type", "application/json")
            exchange.sendResponseHeaders(200, response.size.toLong())
            exchange.responseBody.use { it.write(response) }
        }
        server.start()
        try {
            val links = AffiliateLinkClient("http://127.0.0.1:${server.address.port}").links(
                FlightSearchRequest("BER", "LIS", LocalDate.of(2027, 1, 7))
            )

            assertEquals(2, links.size)
            assertEquals("View current prices on Kiwi", links[0].label)
            assertEquals("View current prices on Aviasales", links[1].label)
            assertContains(paths[0], "provider=KIWI")
            assertContains(paths[1], "provider=AVIASALES")
        } finally {
            server.stop(0)
        }
    }
}
