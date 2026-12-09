package com.farevoya.search.repository

import com.farevoya.search.dto.AirlineSuggestion
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository

@Repository
class AirlineRepository(
    private val jdbcTemplate: JdbcTemplate
) {
    fun find(query: String, limit: Int): List<AirlineSuggestion> = jdbcTemplate.query(
        """
        SELECT iata_code, icao_code, COALESCE(name, alias, iata_code) AS name, alias
        FROM airlines
        WHERE iata_code ILIKE ? OR icao_code ILIKE ? OR name ILIKE ? OR alias ILIKE ?
        ORDER BY CASE WHEN UPPER(iata_code) = UPPER(?) THEN 0 ELSE 1 END, name
        LIMIT ?
        """.trimIndent(),
        { resultSet, _ ->
            AirlineSuggestion(
                iataCode = resultSet.getString("iata_code"),
                icaoCode = resultSet.getString("icao_code"),
                name = resultSet.getString("name"),
                alias = resultSet.getString("alias")
            )
        },
        *arrayOf<Any>("%$query%", "%$query%", "%$query%", "%$query%", query, limit)
    )
}
