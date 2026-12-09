package com.farevoya.chat.controller.telegram

import com.farevoya.chat.dto.telegram.TelegramUpdate
import com.farevoya.chat.service.telegram.TelegramUpdateService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/webhooks")
class TelegramWebhookController(
    private val updates: TelegramUpdateService
) {
    @PostMapping("/telegram")
    fun telegram(@RequestBody update: TelegramUpdate): ResponseEntity<Void> {
        updates.handle(update)
        return ResponseEntity.ok().build()
    }
}
