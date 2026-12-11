package com.farevoya.ai.controller

import com.farevoya.ai.provider.AiProviderException
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class AiExceptionHandler {
    @ExceptionHandler(AiProviderException::class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    fun providerUnavailable() = mapOf(
        "code" to "AI_PROVIDER_UNAVAILABLE",
        "message" to "AI provider is unavailable"
    )
}
