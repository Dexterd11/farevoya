package com.farevoya.search.exception

class InvalidSearchRequestException(
    val field: String,
    override val message: String
) : RuntimeException(message)
