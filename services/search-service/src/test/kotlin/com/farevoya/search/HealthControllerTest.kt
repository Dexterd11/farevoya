package com.farevoya.search

import com.farevoya.search.controller.HealthController
import kotlin.test.Test
import kotlin.test.assertEquals

class HealthControllerTest {
    @Test
    fun reportsHealthy() {
        assertEquals("UP", HealthController().health()["status"])
    }
}
