package com.farevoya.chat.service

import com.farevoya.chat.dto.WhatsAppWebhookPayload
import com.farevoya.chat.provider.WhatsAppClient
import com.farevoya.chat.search.service.SearchSessionService
import org.springframework.stereotype.Service

@Service
class WhatsAppUpdateService(
    private val whatsapp: WhatsAppClient,
    private val searchSession: SearchSessionService
) {
    fun handle(payload: WhatsAppWebhookPayload) {
        payload.entry
            .flatMap { it.changes }
            .mapNotNull { it.value }
            .flatMap { it.messages }
            .filter { it.type == "text" && !it.from.isNullOrBlank() && !it.text?.body.isNullOrBlank() }
            .forEach { message ->
                val interaction = searchSession.handle("whatsapp:${message.from}", message.text!!.body!!)
                val response = buildString {
                    append(interaction.message)
                    interaction.affiliateLinks.forEach { append("\n\n${it.label}: ${it.url}") }
                }
                whatsapp.sendText(message.from!!, response)
            }
    }
}
