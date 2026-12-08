package com.farevoya.conversation.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class HealthController {
    @GetMapping("/api/v1/health")
    fun health() = mapOf("service" to "conversation-service", "status" to "UP")
}
