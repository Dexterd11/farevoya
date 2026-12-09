package com.farevoya.chat.controller.whatsapp

import com.farevoya.chat.dto.whatsapp.WhatsAppWebhookPayload
import com.farevoya.chat.service.whatsapp.WhatsAppUpdateService
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/webhooks/whatsapp")
class WhatsAppWebhookController(
    private val updates: WhatsAppUpdateService,
    @Value("\${whatsapp.verify-token:}") private val verifyToken: String
) {
    @GetMapping
    fun verify(
        @RequestParam("hub.mode") mode: String?,
        @RequestParam("hub.verify_token") providedToken: String?,
        @RequestParam("hub.challenge") challenge: String?
    ): ResponseEntity<String> = if (mode == "subscribe" && verifyToken.isNotBlank() && providedToken == verifyToken && challenge != null) {
        ResponseEntity.ok(challenge)
    } else {
        ResponseEntity.status(403).build()
    }

    @PostMapping
    fun webhook(@RequestBody payload: WhatsAppWebhookPayload): ResponseEntity<Void> {
        updates.handle(payload)
        return ResponseEntity.ok().build()
    }
}
