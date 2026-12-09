package com.farevoya.search.provider.ignav

import com.farevoya.search.dto.CabinClass
import com.farevoya.search.dto.FlightSearchRequest
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.nio.charset.StandardCharsets
import java.time.LocalDate
import java.util.concurrent.atomic.AtomicReference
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

    private fun successResponse() = """
        {
          "itineraries": [
            {
              "ignav_id": "offer-1",
              "price": { "amount": 325, "currency": "USD" },
              "cabin_class": "economy",
              "bags": { "carry_on": 1, "checked": 2 },
              "outbound": {
                "carrier": "DL",
                "duration_minutes": 360,
                "segments": [
                  {
                    "marketing_carrier_code": "DL",
                    "flight_number": "123",
                    "operating_carrier_name": "Delta Air Lines",
                    "departure_airport": "SFO",
                    "departure_time_local": "2027-01-07T08:30:00",
                    "departure_timezone": "America/Los_Angeles",
                    "arrival_airport": "JFK",
                    "arrival_time_local": "2027-01-07T17:30:00",
                    "arrival_timezone": "America/New_York",
                    "duration_minutes": 360,
                    "aircraft": "A321",
                    "unused_field": "ignored"
                  }
                ]
              }
            }
          ]
        }
    """.trimIndent()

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
