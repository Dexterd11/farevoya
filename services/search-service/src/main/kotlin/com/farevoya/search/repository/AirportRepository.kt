package com.farevoya.search.repository

import com.farevoya.search.dto.AirportSuggestion
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository

@Repository
class AirportRepository(
    private val jdbcTemplate: JdbcTemplate
) {
    fun search(query: String, limit: Int): List<AirportSuggestion> {
        val prefix = "$query%"
        val contains = "%$query%"
        return jdbcTemplate.query(
            """
            SELECT iata_code, name, municipality, iso_country
            FROM airports
            WHERE iata_code IS NOT NULL
              AND (
                iata_code ILIKE ?
                OR icao_code ILIKE ?
                OR name ILIKE ?
                OR municipality ILIKE ?
              )
            ORDER BY
              CASE
                WHEN iata_code ILIKE ? THEN 0
                WHEN icao_code ILIKE ? THEN 1
                WHEN name ILIKE ? THEN 2
                ELSE 3
              END,
              name
            LIMIT ?
            """.trimIndent(),
            { resultSet, _ ->
                AirportSuggestion(
                    iataCode = resultSet.getString("iata_code"),
                    name = resultSet.getString("name"),
                    municipality = resultSet.getString("municipality"),
                    countryCode = resultSet.getString("iso_country")
                )
            },
            prefix,
            prefix,
            contains,
            contains,
            prefix,
            prefix,
            contains,
            limit
        )
    }
}
