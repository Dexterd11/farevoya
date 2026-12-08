package com.farevoya.search.model

import java.math.BigDecimal

data class Money(
    val amount: BigDecimal,
    val currency: String
)
