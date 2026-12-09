package com.farevoya.chat.service.telegram

import com.farevoya.chat.dto.telegram.TelegramUpdate
import com.farevoya.chat.provider.telegram.TelegramClient
import com.farevoya.chat.search.provider.SearchServiceClient
import com.farevoya.chat.search.provider.SearchServiceUnavailableException
import com.farevoya.chat.search.service.ParsedMessage
import com.farevoya.chat.search.service.SearchMessageParser
import com.farevoya.chat.search.service.SearchResponseFormatter
import org.springframework.stereotype.Service

@Service
class TelegramUpdateService(
    private val parser: SearchMessageParser,
    private val searchService: SearchServiceClient,
    private val formatter: SearchResponseFormatter,
    private val telegram: TelegramClient
) {
    fun handle(update: TelegramUpdate) {
        val message = update.message ?: return
        val text = message.text ?: return
        val response = when (val parsed = parser.parse(text)) {
            ParsedMessage.Help -> formatter.help()
            is ParsedMessage.Invalid -> parsed.message
            is ParsedMessage.Search -> try {
                formatter.format(searchService.search(parsed.request))
            } catch (_: SearchServiceUnavailableException) {
                "Flight search is temporarily unavailable. Please try again shortly."
            }
        }
        telegram.sendMessage(message.chat.id, response)
    }
}
