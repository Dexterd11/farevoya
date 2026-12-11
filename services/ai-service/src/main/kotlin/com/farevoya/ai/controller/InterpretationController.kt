package com.farevoya.ai.controller

import com.farevoya.ai.model.InterpretationRequest
import com.farevoya.ai.model.ExtractedFacts
import com.farevoya.ai.service.InterpretationService
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1")
class InterpretationController(private val interpretation: InterpretationService) {
    @PostMapping("/interpret")
    fun interpret(@RequestBody request: InterpretationRequest): ExtractedFacts = interpretation.interpret(request)
}
