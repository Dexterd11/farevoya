package com.farevoya.chat.provider.whatsapp

import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient

@Component
class WhatsAppClient(
    @Value("\${whatsapp.access-token:}") private val accessToken: String,
    @Value("\${whatsapp.phone-number-id:}") private val phoneNumberId: String,
    @Value("\${whatsapp.api-base-url:https://graph.facebook.com/v21.0}") apiBaseUrl: String
) {
    private val client = RestClient.builder()
        .baseUrl(apiBaseUrl)
        .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer $accessToken")
        .build()

    fun sendText(to: String, text: String) {
        require(accessToken.isNotBlank()) { "WHATSAPP_ACCESS_TOKEN is required to send WhatsApp messages" }
        require(phoneNumberId.isNotBlank()) { "WHATSAPP_PHONE_NUMBER_ID is required to send WhatsApp messages" }
        client.post()
            .uri("/$phoneNumberId/messages")
            .contentType(MediaType.APPLICATION_JSON)
            .body(WhatsAppTextMessage(to = to, text = WhatsAppOutboundText(text)))
            .retrieve()
            .toBodilessEntity()
    }
}

private data class WhatsAppTextMessage(
    val messaging_product: String = "whatsapp",
    val recipient_type: String = "individual",
    val to: String,
    val type: String = "text",
    val text: WhatsAppOutboundText
)

private data class WhatsAppOutboundText(
    val body: String
)
