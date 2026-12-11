package com.farevoya.chat.provider

import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.nio.charset.StandardCharsets
import java.util.concurrent.atomic.AtomicReference
import kotlin.test.assertContains
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test

class TelegramClientTest {
    @Test
    fun `posts send message request to Telegram API`() {
        val path = AtomicReference("")
        val body = AtomicReference("")
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            path.set(exchange.requestURI.path)
            body.set(exchange.requestBody.readBytes().toString(StandardCharsets.UTF_8))
            val response = "{\"ok\":true}".toByteArray(StandardCharsets.UTF_8)
            exchange.responseHeaders.add("Content-Type", "application/json")
            exchange.sendResponseHeaders(200, response.size.toLong())
            exchange.responseBody.use { it.write(response) }
        }
        server.start()
        try {
            TelegramClient("test-token", "http://127.0.0.1:${server.address.port}").sendMessage(42, "hello")

            assertEquals("/bottest-token/sendMessage", path.get())
            assertContains(body.get(), "\"chat_id\":42")
            assertContains(body.get(), "\"text\":\"hello\"")
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun `adds affiliate buttons to Telegram message`() {
        val body = AtomicReference("")
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            body.set(exchange.requestBody.readBytes().toString(StandardCharsets.UTF_8))
            val response = "{\"ok\":true}".toByteArray(StandardCharsets.UTF_8)
            exchange.sendResponseHeaders(200, response.size.toLong())
            exchange.responseBody.use { it.write(response) }
        }
        server.start()
        try {
            TelegramClient("test-token", "http://127.0.0.1:${server.address.port}").sendMessage(
                42,
                "results",
                listOf(TelegramButton("View current prices on Kiwi", "https://kiwi.example"))
            )

            assertContains(body.get(), "View current prices on Kiwi")
            assertContains(body.get(), "https://kiwi.example")
        } finally {
            server.stop(0)
        }
    }
}
