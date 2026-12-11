package com.farevoya.chat.search.provider

import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.nio.charset.StandardCharsets
import java.time.LocalDate
import java.util.concurrent.atomic.AtomicReference
import kotlin.test.assertContains
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test

class SearchServiceClientTest {
    @Test
    fun `posts search request and maps normalized response`() {
        val path = AtomicReference("")
        val body = AtomicReference("")
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            path.set(exchange.requestURI.path)
            body.set(exchange.requestBody.readBytes().toString(StandardCharsets.UTF_8))
            val response = javaClass.getResource("/fixtures/search-response.json")!!.readText().toByteArray(StandardCharsets.UTF_8)
            exchange.responseHeaders.add("Content-Type", "application/json")
            exchange.sendResponseHeaders(200, response.size.toLong())
            exchange.responseBody.use { it.write(response) }
        }
        server.start()
        try {
            val result = SearchServiceClient("http://127.0.0.1:${server.address.port}").search(
                com.farevoya.chat.search.dto.FlightSearchRequest("SFO", "JFK", LocalDate.of(2027, 1, 7))
            )

            assertEquals("/api/v1/searches", path.get())
            assertContains(body.get(), "\"origin\":\"SFO\"")
            assertEquals(1, result.totalOffers)
            assertEquals(true, result.cached)
            assertEquals("325.00", result.offers.single().price.amount.toPlainString())
        } finally {
            server.stop(0)
        }
    }
}
