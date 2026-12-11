package com.farevoya.ai.service

import com.farevoya.ai.application.MessageInterpreter
import com.farevoya.ai.model.InterpretationRequest
import com.farevoya.ai.model.ExtractedFacts
import com.farevoya.ai.model.LocationDraft
import java.time.LocalDate
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test

class InterpretationServiceTest {
    @Test
    fun `returns structured draft from interpreter`() {
        val expected = ExtractedFacts(
            origin = LocationDraft("San Fran", "SFO"),
            destination = LocationDraft("Manila", "MNL"),
            departureMonth = "2027-10",
            returnMonth = "2027-11"
        )
        val service = InterpretationService(MessageInterpreter { expected })

        val result = service.interpret(InterpretationRequest("From San Fran to Manila", "en", "Europe/Amsterdam", LocalDate.of(2026, 12, 11)))

        assertEquals(expected, result)
    }
}
