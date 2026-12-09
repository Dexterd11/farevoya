package com.farevoya.chat.provider.whatsapp

import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.nio.charset.StandardCharsets
import java.util.concurrent.atomic.AtomicReference
import kotlin.test.assertContains
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test

class WhatsAppClientTest {
    @Test
    fun `posts text message to WhatsApp Cloud API`() {
        val path = AtomicReference("")
        val authorization = AtomicReference("")
        val body = AtomicReference("")
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            path.set(exchange.requestURI.path)
            authorization.set(exchange.requestHeaders.getFirst("Authorization"))
            body.set(exchange.requestBody.readBytes().toString(StandardCharsets.UTF_8))
            val response = "{\"messages\":[{\"id\":\"message-1\"}]}".toByteArray(StandardCharsets.UTF_8)
            exchange.responseHeaders.add("Content-Type", "application/json")
            exchange.sendResponseHeaders(200, response.size.toLong())
            exchange.responseBody.use { it.write(response) }
        }
        server.start()
        try {
            WhatsAppClient("test-access-token", "phone-123", "http://127.0.0.1:${server.address.port}")
                .sendText("15551234567", "hello")

            assertEquals("/phone-123/messages", path.get())
            assertEquals("Bearer test-access-token", authorization.get())
            assertContains(body.get(), "\"messaging_product\":\"whatsapp\"")
            assertContains(body.get(), "\"to\":\"15551234567\"")
            assertContains(body.get(), "\"body\":\"hello\"")
        } finally {
            server.stop(0)
        }
    }
}
