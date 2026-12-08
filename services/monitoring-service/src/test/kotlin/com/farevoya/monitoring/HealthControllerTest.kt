package com.farevoya.monitoring

import kotlin.test.Test
import kotlin.test.assertEquals

class HealthControllerTest {
    @Test
    fun reportsHealthy() {
        assertEquals("UP", HealthController().health()["status"])
    }
}
