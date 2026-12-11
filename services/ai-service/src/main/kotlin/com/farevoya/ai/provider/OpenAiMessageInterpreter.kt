package com.farevoya.ai.provider

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.core.JsonProcessingException
import com.farevoya.ai.application.MessageInterpreter
import com.farevoya.ai.model.InterpretationRequest
import com.farevoya.ai.model.ExtractedFacts
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException

class AiProviderException(cause: Throwable) : RuntimeException("AI provider is unavailable", cause)

@Component
class OpenAiMessageInterpreter(
    @Value("\${openai.api-key:}") private val apiKey: String,
    @Value("\${openai.base-url:https://api.openai.com/v1}") baseUrl: String,
    @Value("\${openai.model:gpt-4o-mini}") private val model: String,
    private val objectMapper: ObjectMapper
) : MessageInterpreter {
    private val client = RestClient.builder()
        .baseUrl(baseUrl)
        .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer $apiKey")
        .build()

    override fun interpret(request: InterpretationRequest): ExtractedFacts {
        if (apiKey.isBlank()) {
            throw AiProviderException(IllegalStateException("OPENAI_API_KEY is required for AI interpretation"))
        }
        return try {
            val response = client.post()
                .uri("/chat/completions")
                .contentType(MediaType.APPLICATION_JSON)
                .body(OpenAiRequest(model, listOf(
                    OpenAiMessage("system", SYSTEM_PROMPT),
                    OpenAiMessage("user", objectMapper.writeValueAsString(request))
                ), mapOf("type" to "json_object")))
                .retrieve()
                .body(OpenAiResponse::class.java)
                ?: throw IllegalStateException("AI provider returned an empty response")
            val content = response.choices.firstOrNull()?.message?.content
                ?: throw IllegalStateException("AI provider returned no structured content")
            objectMapper.readValue(content, ExtractedFacts::class.java)
        } catch (exception: RestClientException) {
            throw AiProviderException(exception)
        } catch (exception: JsonProcessingException) {
            throw AiProviderException(exception)
        }
    }

    private companion object {
        const val SYSTEM_PROMPT = """
Extract facts from the user's latest flight-search message. Return only one JSON object with these fields:
origin, destination, departureDate, returnDate, departureMonth, returnMonth, adults, cabinClass, preferredAirline.
Use null for facts not stated in this message. Do not decide what to ask, calculate missing fields, generate a reply, call search, rank flights, or add inferred requirements.
Never invent IATA codes. A location may contain text and an IATA code only when the code is explicitly known from the message or an unambiguous common airport name.
Use ISO dates for exact dates and YYYY-MM for month-only dates. Resolve relative dates using referenceDate, timezone, and locale.
Use cabinClass values ECONOMY, PREMIUM_ECONOMY, BUSINESS, or FIRST when stated. preferredAirline is optional.
"""
    }
}

private data class OpenAiRequest(
    val model: String,
    val messages: List<OpenAiMessage>,
    val response_format: Map<String, String>
)

private data class OpenAiMessage(val role: String, val content: String)

private data class OpenAiResponse(val choices: List<OpenAiChoice> = emptyList())

private data class OpenAiChoice(val message: OpenAiMessage)
