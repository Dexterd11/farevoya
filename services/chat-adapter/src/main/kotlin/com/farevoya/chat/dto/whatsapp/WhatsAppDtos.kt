package com.farevoya.chat.dto.whatsapp

import com.fasterxml.jackson.annotation.JsonIgnoreProperties

@JsonIgnoreProperties(ignoreUnknown = true)
data class WhatsAppWebhookPayload(
    val entry: List<WhatsAppEntry> = emptyList()
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class WhatsAppEntry(
    val changes: List<WhatsAppChange> = emptyList()
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class WhatsAppChange(
    val value: WhatsAppValue? = null
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class WhatsAppValue(
    val messages: List<WhatsAppMessage> = emptyList()
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class WhatsAppMessage(
    val from: String? = null,
    val type: String? = null,
    val text: WhatsAppText? = null
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class WhatsAppText(
    val body: String? = null
)
