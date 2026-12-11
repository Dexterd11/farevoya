package com.farevoya.ai.application

import com.farevoya.ai.model.InterpretationRequest
import com.farevoya.ai.model.ExtractedFacts

fun interface MessageInterpreter {
    fun interpret(request: InterpretationRequest): ExtractedFacts
}
