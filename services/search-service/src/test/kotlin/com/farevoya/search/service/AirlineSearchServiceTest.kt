package com.farevoya.search.service

import com.farevoya.search.dto.AirlineSuggestion
import com.farevoya.search.repository.AirlineRepository
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import kotlin.test.assertEquals

class AirlineSearchServiceTest {
    private val repository = Mockito.mock(AirlineRepository::class.java)
    private val service = AirlineSearchService(repository)

    @Test
    fun `ignores short queries`() {
        assertEquals(emptyList(), service.search(" A ", 8))
        Mockito.verifyNoInteractions(repository)
    }

    @Test
    fun `trims query and bounds result limit`() {
        val expected = listOf(AirlineSuggestion("DL", "DAL", "Delta Air Lines", null))
        Mockito.`when`(repository.find("delta", 10)).thenReturn(expected)

        assertEquals(expected, service.search("  delta  ", 100))
        Mockito.verify(repository).find("delta", 10)
    }
}
