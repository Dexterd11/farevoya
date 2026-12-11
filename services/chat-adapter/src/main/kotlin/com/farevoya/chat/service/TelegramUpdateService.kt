package com.farevoya.chat.service

import com.farevoya.chat.dto.TelegramUpdate
import com.farevoya.chat.provider.TelegramClient
import com.farevoya.chat.provider.TelegramButton
import com.farevoya.chat.search.service.SearchSessionService
import org.springframework.stereotype.Service

@Service
class TelegramUpdateService(
    private val telegram: TelegramClient,
    private val searchSession: SearchSessionService
) {
    fun handle(update: TelegramUpdate) {
        val message = update.message ?: return
        val text = message.text ?: return
        val interaction = searchSession.handle("telegram:${message.chat.id}", text)
        val buttons = interaction.affiliateLinks.map { TelegramButton(it.label, it.url) }
        telegram.sendMessage(message.chat.id, interaction.message, buttons)
    }
}
