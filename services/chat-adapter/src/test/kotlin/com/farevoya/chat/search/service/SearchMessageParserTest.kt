package com.farevoya.chat.search.service

import kotlin.test.assertEquals
import kotlin.test.assertIs
import org.junit.jupiter.api.Test

class SearchMessageParserTest {
    private val parser = SearchMessageParser()

    @Test
    fun `parses one way search command`() {
        val result = assertIs<ParsedMessage.Search>(parser.parse("/search sfo jfk 2027-01-07"))

        assertEquals("SFO", result.request.origin)
        assertEquals("JFK", result.request.destination)
        assertEquals("2027-01-07", result.request.departureDate.toString())
        assertEquals(null, result.request.returnDate)
    }

    @Test
    fun `parses return search with bot command suffix and plain text`() {
        val command = assertIs<ParsedMessage.Search>(parser.parse("/search@farevoya_bot SFO JFK 2027-01-07 2027-01-14"))
        val plain = assertIs<ParsedMessage.Search>(parser.parse("SFO JFK 2027-01-07 2027-01-14"))

        assertEquals(command.request, plain.request)
    }

    @Test
    fun `rejects invalid commands routes and date ranges`() {
        assertIs<ParsedMessage.Invalid>(parser.parse("/search SFO JFK"))
        assertIs<ParsedMessage.Invalid>(parser.parse("/search SF JFK 2027-01-07"))
        assertIs<ParsedMessage.Invalid>(parser.parse("/search SFO JFK 2027-01-07 2026-01-07"))
        assertIs<ParsedMessage.Invalid>(parser.parse("/unknown SFO JFK 2027-01-07"))
    }

    @Test
    fun `recognizes help`() {
        assertIs<ParsedMessage.Help>(parser.parse("/help"))
        assertIs<ParsedMessage.Help>(parser.parse("/start"))
    }
}
