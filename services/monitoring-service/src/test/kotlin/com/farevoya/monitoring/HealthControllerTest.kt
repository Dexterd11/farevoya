package com.farevoya.monitoring

import com.farevoya.monitoring.controller.HealthController
import kotlin.test.Test
import kotlin.test.assertEquals

class HealthControllerTest {
    @Test
    fun reportsHealthy() {
        assertEquals("UP", HealthController().health()["status"])
    }
}
