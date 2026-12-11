package com.farevoya.ai.service

import com.farevoya.ai.application.MessageInterpreter
import com.farevoya.ai.model.InterpretationRequest
import com.farevoya.ai.model.ExtractedFacts
import org.springframework.stereotype.Service

@Service
class InterpretationService(private val interpreter: MessageInterpreter) {
    fun interpret(request: InterpretationRequest): ExtractedFacts = interpreter.interpret(request)
}
