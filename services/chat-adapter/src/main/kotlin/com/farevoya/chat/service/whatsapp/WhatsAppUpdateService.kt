package com.farevoya.chat.service.whatsapp

import com.farevoya.chat.dto.whatsapp.WhatsAppWebhookPayload
import com.farevoya.chat.provider.whatsapp.WhatsAppClient
import com.farevoya.chat.search.provider.SearchServiceClient
import com.farevoya.chat.search.provider.SearchServiceUnavailableException
import com.farevoya.chat.search.service.ParsedMessage
import com.farevoya.chat.search.service.SearchMessageParser
import com.farevoya.chat.search.service.SearchResponseFormatter
import org.springframework.stereotype.Service

@Service
class WhatsAppUpdateService(
    private val searchService: SearchServiceClient,
    private val formatter: SearchResponseFormatter,
    private val parser: SearchMessageParser,
    private val whatsapp: WhatsAppClient
) {
    fun handle(payload: WhatsAppWebhookPayload) {
        payload.entry
            .flatMap { it.changes }
            .mapNotNull { it.value }
            .flatMap { it.messages }
            .filter { it.type == "text" && !it.from.isNullOrBlank() && !it.text?.body.isNullOrBlank() }
            .forEach { message ->
                val response = when (val parsed = parser.parse(message.text!!.body!!)) {
                    ParsedMessage.Help -> formatter.help()
                    is ParsedMessage.Invalid -> parsed.message
                    is ParsedMessage.Search -> try {
                        formatter.format(searchService.search(parsed.request))
                    } catch (_: SearchServiceUnavailableException) {
                        "Flight search is temporarily unavailable. Please try again shortly."
                    }
                }
                whatsapp.sendText(message.from!!, response)
            }
    }
}
