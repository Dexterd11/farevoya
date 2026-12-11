package com.farevoya.chat.provider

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

    fun sendMessage(chatId: Long, text: String, buttons: List<TelegramButton> = emptyList()) {
        require(botToken.isNotBlank()) { "TELEGRAM_BOT_TOKEN is required to send Telegram messages" }
        client.post()
            .uri("/bot$botToken/sendMessage")
            .contentType(MediaType.APPLICATION_JSON)
            .body(TelegramSendMessage(chatId, text, buttons.takeIf { it.isNotEmpty() }?.let { TelegramInlineKeyboardMarkup(listOf(it)) }))
            .retrieve()
            .toBodilessEntity()
    }
}

private data class TelegramSendMessage(
    val chat_id: Long,
    val text: String,
    val reply_markup: TelegramInlineKeyboardMarkup? = null
)

data class TelegramButton(
    val text: String,
    val url: String
)

private data class TelegramInlineKeyboardMarkup(
    val inline_keyboard: List<List<TelegramButton>>
)
