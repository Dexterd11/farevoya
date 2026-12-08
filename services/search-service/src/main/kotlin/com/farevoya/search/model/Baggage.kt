package com.farevoya.search.model

import java.math.BigDecimal

data class Baggage(
    val carryOn: BaggageAllowance? = null,
    val checked: BaggageAllowance? = null
)

data class BaggageAllowance(
    val pieces: Int? = null,
    val weight: BigDecimal? = null,
    val weightUnit: WeightUnit? = null
)

enum class WeightUnit {
    KILOGRAMS,
    POUNDS
}
