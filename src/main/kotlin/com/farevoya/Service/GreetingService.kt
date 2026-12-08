package com.farevoya.Service

import com.farevoya.Api.CreateGreetingRequest
import com.farevoya.Api.GreetingResponse
import com.farevoya.Model.Greeting
import com.farevoya.Repository.GreetingRepository
import org.springframework.stereotype.Service

@Service
class GreetingService(private val greetingRepository: GreetingRepository) {
    fun findAll(): List<GreetingResponse> = greetingRepository.findAll().map(::toResponse)

    fun create(request: CreateGreetingRequest): GreetingResponse =
        greetingRepository.save(Greeting(message = request.message)).let(::toResponse)

    private fun toResponse(greeting: Greeting): GreetingResponse =
        GreetingResponse(id = requireNotNull(greeting.id), message = greeting.message)
}
