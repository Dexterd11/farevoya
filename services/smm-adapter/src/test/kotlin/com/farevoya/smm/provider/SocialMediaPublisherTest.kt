package com.farevoya.smm.provider

import com.farevoya.smm.config.MetaPlatformProperties
import com.farevoya.smm.config.SmmProperties
import com.farevoya.smm.config.TextPlatformProperties
import com.farevoya.smm.model.PublishRequest
import com.farevoya.smm.model.SocialPlatform
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.nio.charset.StandardCharsets
import kotlin.test.assertEquals
import kotlin.test.assertContains
import org.junit.jupiter.api.Test

class SocialMediaPublisherTest {
    @Test
    fun `publishes a text post to X`() {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        var body = ""
        server.createContext("/2/tweets") { exchange ->
            body = exchange.requestBody.readBytes().toString(StandardCharsets.UTF_8)
            respond(exchange, "{\"data\":{\"id\":\"x-1\"}}")
        }
        server.start()
        try {
            val publisher = XPublisher(SmmProperties(x = TextPlatformProperties(true, "http://127.0.0.1:${server.address.port}", "token")))
            val result = publisher.publish(PublishRequest("one", setOf(SocialPlatform.X), "Hello X"))

            assertEquals("x-1", result.externalId)
            assertContains(body, "Hello X")
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun `creates and publishes a Threads text container`() {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        val paths = mutableListOf<String>()
        server.createContext("/user-1/threads") { exchange ->
            paths += exchange.requestURI.path
            respond(exchange, "{\"id\":\"thread-creation\"}")
        }
        server.createContext("/user-1/threads_publish") { exchange ->
            paths += exchange.requestURI.path
            respond(exchange, "{\"id\":\"thread-1\"}")
        }
        server.start()
        try {
            val publisher = ThreadsPublisher(SmmProperties(threads = MetaPlatformProperties(true, "http://127.0.0.1:${server.address.port}", "token", "user-1")))
            val result = publisher.publish(PublishRequest("one", setOf(SocialPlatform.THREADS), "Hello Threads"))

            assertEquals("thread-1", result.externalId)
            assertEquals(listOf("/user-1/threads", "/user-1/threads_publish"), paths)
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun `creates and publishes an Instagram image container`() {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        val paths = mutableListOf<String>()
        server.createContext("/ig-1/media") { exchange ->
            paths += exchange.requestURI.path
            respond(exchange, "{\"id\":\"media-creation\"}")
        }
        server.createContext("/ig-1/media_publish") { exchange ->
            paths += exchange.requestURI.path
            respond(exchange, "{\"id\":\"media-1\"}")
        }
        server.start()
        try {
            val publisher = InstagramPublisher(SmmProperties(instagram = MetaPlatformProperties(true, "http://127.0.0.1:${server.address.port}", "token", "ig-1")))
            val result = publisher.publish(PublishRequest("one", setOf(SocialPlatform.INSTAGRAM), "Hello Instagram", "https://example.com/image.jpg"))

            assertEquals("media-1", result.externalId)
            assertEquals(listOf("/ig-1/media", "/ig-1/media_publish"), paths)
        } finally {
            server.stop(0)
        }
    }

    private fun respond(exchange: com.sun.net.httpserver.HttpExchange, body: String) {
        val bytes = body.toByteArray(StandardCharsets.UTF_8)
        exchange.responseHeaders.add("Content-Type", "application/json")
        exchange.sendResponseHeaders(200, bytes.size.toLong())
        exchange.responseBody.use { it.write(bytes) }
    }
}
