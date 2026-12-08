package com.farevoya.Controller

import com.farevoya.Api.CreateGreetingRequest
import com.farevoya.Api.GreetingResponse
import com.farevoya.Service.GreetingService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/greetings")
class GreetingController(private val greetingService: GreetingService) {
    @GetMapping
    fun findAll(): List<GreetingResponse> = greetingService.findAll()

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody request: CreateGreetingRequest): GreetingResponse =
        greetingService.create(request)
}
