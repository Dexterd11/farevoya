package com.farevoya.conversation

import com.farevoya.conversation.controller.HealthController
import kotlin.test.Test
import kotlin.test.assertEquals

class HealthControllerTest {
    @Test
    fun reportsHealthy() {
        assertEquals("UP", HealthController().health()["status"])
    }
}
