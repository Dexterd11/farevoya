package com.farevoya.ai.provider

import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.farevoya.ai.model.InterpretationRequest
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.nio.charset.StandardCharsets
import java.time.LocalDate
import java.util.concurrent.atomic.AtomicReference
import kotlin.test.assertContains
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test

class OpenAiMessageInterpreterTest {
    @Test
    fun `maps structured ChatGPT response into a search draft`() {
        val requestBody = AtomicReference("")
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/chat/completions") { exchange ->
            requestBody.set(exchange.requestBody.readBytes().toString(StandardCharsets.UTF_8))
            val response = """
                {"choices":[{"message":{"role":"assistant","content":"{\"origin\":\"SFO\",\"destination\":\"MNL\",\"departureMonth\":\"2027-10\",\"returnMonth\":\"2027-11\"}"}}]}
            """.trimIndent().toByteArray(StandardCharsets.UTF_8)
            exchange.responseHeaders.add("Content-Type", "application/json")
            exchange.sendResponseHeaders(200, response.size.toLong())
            exchange.responseBody.use { it.write(response) }
        }
        server.start()
        try {
            val result = OpenAiMessageInterpreter(
                "test-key",
                "http://127.0.0.1:${server.address.port}",
                "test-model",
                jacksonObjectMapper().registerModule(JavaTimeModule())
            ).interpret(InterpretationRequest("From San Fran to Manila", "en", "Europe/Amsterdam", LocalDate.of(2026, 12, 11)))

            assertEquals("SFO", result.origin?.iataCode)
            assertEquals("2027-10", result.departureMonth)
            assertEquals("2027-11", result.returnMonth)
            assertContains(requestBody.get(), "test-model")
            assertContains(requestBody.get(), "From San Fran to Manila")
        } finally {
            server.stop(0)
        }
    }
}
