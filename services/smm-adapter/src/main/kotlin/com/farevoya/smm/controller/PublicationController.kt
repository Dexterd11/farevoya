package com.farevoya.smm.controller

import com.farevoya.smm.model.PublishRequest
import com.farevoya.smm.model.PublishResponse
import com.farevoya.smm.service.SmmPublicationService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1")
class PublicationController(private val publications: SmmPublicationService) {
    @PostMapping("/publish")
    fun publish(@Valid @RequestBody request: PublishRequest): ResponseEntity<PublishResponse> =
        ResponseEntity.ok(publications.publish(request))
}
