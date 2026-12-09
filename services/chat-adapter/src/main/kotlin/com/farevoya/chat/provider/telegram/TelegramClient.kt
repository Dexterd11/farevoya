package com.farevoya.chat.provider.telegram

import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient

@Component
class TelegramClient(
    @Value("\${telegram.bot-token:}") private val botToken: String,
    @Value("\${telegram.api-base-url:https://api.telegram.org}") apiBaseUrl: String
) {
    private val client = RestClient.builder().baseUrl(apiBaseUrl).build()

    fun sendMessage(chatId: Long, text: String) {
        require(botToken.isNotBlank()) { "TELEGRAM_BOT_TOKEN is required to send Telegram messages" }
        client.post()
            .uri("/bot$botToken/sendMessage")
            .contentType(MediaType.APPLICATION_JSON)
            .body(TelegramSendMessage(chatId, text))
            .retrieve()
            .toBodilessEntity()
    }
}

private data class TelegramSendMessage(
    val chat_id: Long,
    val text: String
)
