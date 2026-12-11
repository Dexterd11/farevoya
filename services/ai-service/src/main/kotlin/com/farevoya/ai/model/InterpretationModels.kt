package com.farevoya.ai.model

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JsonDeserializer
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.annotation.JsonDeserialize
import java.time.LocalDate

data class InterpretationRequest(
    val message: String,
    val locale: String = "en",
    val timezone: String = "UTC",
    val referenceDate: LocalDate
)

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonDeserialize(using = ExtractedFactsDeserializer::class)
data class ExtractedFacts(
    val origin: LocationDraft? = null,
    val destination: LocationDraft? = null,
    val departureDate: LocalDate? = null,
    val returnDate: LocalDate? = null,
    val departureMonth: String? = null,
    val returnMonth: String? = null,
    val adults: Int? = null,
    val cabinClass: String? = null,
    val preferredAirline: String? = null
)

data class LocationDraft(
    val text: String? = null,
    val iataCode: String? = null
)

class ExtractedFactsDeserializer : JsonDeserializer<ExtractedFacts>() {
    override fun deserialize(parser: JsonParser, context: DeserializationContext): ExtractedFacts {
        val node = parser.codec.readTree<JsonNode>(parser)
        return ExtractedFacts(
            origin = node.location("origin"),
            destination = node.location("destination"),
            departureDate = node.date("departureDate"),
            returnDate = node.date("returnDate"),
            departureMonth = node.text("departureMonth"),
            returnMonth = node.text("returnMonth"),
            adults = node.get("adults")?.takeIf(JsonNode::isIntegralNumber)?.asInt(),
            cabinClass = node.text("cabinClass"),
            preferredAirline = node.text("preferredAirline")
        )
    }

    private fun JsonNode.text(field: String): String? = get(field)?.takeIf(JsonNode::isTextual)?.asText()

    private fun JsonNode.location(field: String): LocationDraft? {
        val value = get(field) ?: return null
        if (value.isTextual) return LocationDraft(text = value.asText(), iataCode = value.asText())
        if (!value.isObject) return null
        return LocationDraft(value.text("text"), value.text("iataCode"))
    }

    private fun JsonNode.date(field: String): LocalDate? {
        val value = get(field) ?: return null
        if (value.isTextual) return parseDate(value.asText())
        if (!value.isObject) return null
        value.text("date")?.let { return parseDate(it) }
        val year = value.number("year") ?: return null
        val month = value.number("month") ?: return null
        val day = value.number("day") ?: return null
        return runCatching { LocalDate.of(year, month, day) }.getOrNull()
    }

    private fun JsonNode.number(field: String): Int? = get(field)?.takeIf(JsonNode::isIntegralNumber)?.asInt()

    private fun parseDate(value: String): LocalDate? = runCatching { LocalDate.parse(value) }.getOrNull()
}
