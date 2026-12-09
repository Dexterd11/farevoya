package com.farevoya.search.provider.ignav

import com.farevoya.search.dto.CabinClass
import com.farevoya.search.dto.FlightSearchRequest
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.nio.charset.StandardCharsets
import java.time.LocalDate
import java.util.concurrent.atomic.AtomicReference
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.junit.jupiter.api.Test
import org.springframework.web.client.HttpServerErrorException

class IgnavFlightSupplierAdapterTest {
    @Test
    fun `sends one way request and maps response fields`() = withServer(successResponse()) { server, requestPath, requestBody ->
        val adapter = adapter(server)
        val offers = adapter.search(request(directOnly = true))

        assertEquals("/api/fares/one-way", requestPath.get())
        assertEquals(true, requestBody.get().contains("\"origin\":\"SFO\""))
        assertEquals(true, requestBody.get().contains("\"destination\":\"JFK\""))
        assertEquals(true, requestBody.get().contains("\"max_stops\":0"))
        assertEquals(false, requestBody.get().contains("return_date"))
        assertEquals(1, offers.size)
        assertEquals("offer-1", offers.single().id)
        assertEquals("USD", offers.single().price.currency)
        assertEquals("SFO", offers.single().itineraries.single().segments.single().departure.iataCode)
        assertEquals("DL", offers.single().itineraries.single().segments.single().marketingAirline.iataCode)
        assertEquals(1, offers.single().baggage?.carryOn?.pieces)
    }

    @Test
    fun `sends round trip request with return date`() = withServer("{\"itineraries\":[]}") { server, requestPath, requestBody ->
        val adapter = adapter(server)
        adapter.search(request(returnDate = LocalDate.of(2027, 1, 14), cabinClass = CabinClass.BUSINESS))

        assertEquals("/api/fares/round-trip", requestPath.get())
        assertEquals(true, requestBody.get().contains("\"return_date\":\"2027-01-14\""))
        assertEquals(true, requestBody.get().contains("\"cabin_class\":\"business\""))
    }

    @Test
    fun `returns no offers when provider returns no itineraries`() = withServer("{\"itineraries\":[]}") { server, _, _ ->
        assertEquals(emptyList(), adapter(server).search(request()))
    }

    @Test
    fun `propagates provider server errors`() = withServer("{\"error\":\"temporarily unavailable\"}", status = 503) { server, _, _ ->
        assertFailsWith<HttpServerErrorException> {
            adapter(server).search(request())
        }
    }

    @Test
    fun `retries transient provider errors and succeeds`() {
        val attempts = AtomicInteger(0)
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            val attempt = attempts.incrementAndGet()
            val status = if (attempt == 1) 503 else 200
            val body = if (status == 200) successResponse() else "{\"error\":\"retry\"}"
            val bytes = body.toByteArray(StandardCharsets.UTF_8)
            exchange.responseHeaders.add("Content-Type", "application/json")
            exchange.sendResponseHeaders(status, bytes.size.toLong())
            exchange.responseBody.use { it.write(bytes) }
        }
        server.start()
        try {
            val offers = IgnavFlightSupplierAdapter(
                "http://127.0.0.1:${server.address.port}",
                "test-api-key",
                "US",
                maxAttempts = 2,
                retryBackoff = java.time.Duration.ZERO,
                requestsPerSecond = 0
            ).search(request())

            assertEquals(2, attempts.get())
            assertEquals("offer-1", offers.single().id)
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun `does not exceed the deadline when retry after is longer than remaining time`() {
        val attempts = AtomicInteger(0)
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            attempts.incrementAndGet()
            val bytes = "{\"error\":\"rate limited\"}".toByteArray(StandardCharsets.UTF_8)
            exchange.responseHeaders.add("Content-Type", "application/json")
            exchange.responseHeaders.add("Retry-After", "60")
            exchange.sendResponseHeaders(429, bytes.size.toLong())
            exchange.responseBody.use { it.write(bytes) }
        }
        server.start()
        try {
            assertFailsWith<org.springframework.web.client.HttpClientErrorException> {
                IgnavFlightSupplierAdapter(
                    "http://127.0.0.1:${server.address.port}",
                    "test-api-key",
                    "US",
                    totalTimeout = java.time.Duration.ofMillis(100),
                    maxAttempts = 3,
                    requestsPerSecond = 0
                ).search(request())
            }
            assertEquals(1, attempts.get())
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun `fails on provider read timeout without retry when configured`() {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            Thread.sleep(150)
            val bytes = "{\"itineraries\":[]}".toByteArray(StandardCharsets.UTF_8)
            exchange.responseHeaders.add("Content-Type", "application/json")
            exchange.sendResponseHeaders(200, bytes.size.toLong())
            exchange.responseBody.use { it.write(bytes) }
        }
        server.start()
        try {
            assertFailsWith<org.springframework.web.client.ResourceAccessException> {
                IgnavFlightSupplierAdapter(
                    "http://127.0.0.1:${server.address.port}",
                    "test-api-key",
                    "US",
                    readTimeout = java.time.Duration.ofMillis(25),
                    maxAttempts = 1,
                    requestsPerSecond = 0
                ).search(request())
            }
        } finally {
            server.stop(0)
        }
    }

    private fun adapter(server: HttpServer) = IgnavFlightSupplierAdapter(
        "http://127.0.0.1:${server.address.port}",
        "test-api-key",
        "US"
    )

    private fun request(
        returnDate: LocalDate? = null,
        cabinClass: CabinClass = CabinClass.ECONOMY,
        directOnly: Boolean = false
    ) = FlightSearchRequest(
        origin = "SFO",
        destination = "JFK",
        departureDate = LocalDate.of(2027, 1, 7),
        returnDate = returnDate,
        adults = 2,
        cabinClass = cabinClass,
        directOnly = directOnly
    )

    private fun successResponse() = javaClass.getResource("/fixtures/ignav/one-way-response.json")!!.readText()

    private fun withServer(
        responseBody: String,
        status: Int = 200,
        test: (HttpServer, AtomicReference<String>, AtomicReference<String>) -> Unit
    ) {
        val requestPath = AtomicReference("")
        val requestBody = AtomicReference("")
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            requestPath.set(exchange.requestURI.path)
            requestBody.set(exchange.requestBody.readBytes().toString(StandardCharsets.UTF_8))
            val bytes = responseBody.toByteArray(StandardCharsets.UTF_8)
            exchange.responseHeaders.add("Content-Type", "application/json")
            exchange.sendResponseHeaders(status, bytes.size.toLong())
            exchange.responseBody.use { it.write(bytes) }
        }
        server.start()
        try {
            test(server, requestPath, requestBody)
        } finally {
            server.stop(0)
        }
    }
}
