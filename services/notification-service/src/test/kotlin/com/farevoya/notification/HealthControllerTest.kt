package com.farevoya.notification

import com.farevoya.notification.controller.HealthController
import kotlin.test.Test
import kotlin.test.assertEquals

class HealthControllerTest {
    @Test
    fun reportsHealthy() {
        assertEquals("UP", HealthController().health()["status"])
    }
}
