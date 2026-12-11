package com.farevoya.chat.provider

import com.farevoya.chat.dto.AiInterpretationRequest
import com.farevoya.chat.dto.ExtractedFacts
import java.time.LocalDate
import java.time.ZoneId
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException

class AiServiceUnavailableException(cause: Throwable) : RuntimeException("AI service is unavailable", cause)

fun interface MessageInterpretationClient {
    fun interpret(message: String): ExtractedFacts
}

@Component
class AiServiceClient(
    @Value("\${ai-service.base-url:http://ai-service:8080}") baseUrl: String
) : MessageInterpretationClient {
    private val client = RestClient.builder().baseUrl(baseUrl).build()

    override fun interpret(message: String): ExtractedFacts = try {
        client.post()
            .uri("/api/v1/interpret")
            .body(
                AiInterpretationRequest(
                    message = message,
                    locale = "en",
                    timezone = ZoneId.systemDefault().id,
                    referenceDate = LocalDate.now()
                )
            )
            .retrieve()
            .body(ExtractedFacts::class.java)
            ?: throw IllegalStateException("AI service returned an empty draft")
    } catch (exception: RestClientException) {
        throw AiServiceUnavailableException(exception)
    }
}
