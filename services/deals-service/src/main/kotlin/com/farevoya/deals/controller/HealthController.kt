package com.farevoya.deals.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class HealthController {
    @GetMapping("/api/v1/health")
    fun health() = mapOf("service" to "deals-service", "status" to "UP")
}
