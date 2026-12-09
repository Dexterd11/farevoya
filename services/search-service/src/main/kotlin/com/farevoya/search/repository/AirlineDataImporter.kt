package com.farevoya.search.repository

import java.nio.file.Files
import java.nio.file.Path
import javax.sql.DataSource
import org.postgresql.copy.CopyManager
import org.postgresql.core.BaseConnection
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Component

@Component
class AirlineDataImporter(
    dataSource: DataSource,
    @Value("\${airline-data-file:importData/iata_airlines.csv}") private val dataFile: String
) : ApplicationRunner {
    private val jdbc = JdbcTemplate(dataSource)
    private val dataSource = dataSource

    override fun run(args: ApplicationArguments) {
        if (jdbc.queryForObject("SELECT COUNT(*) FROM airlines", Long::class.java) != 0L) return

        val path = Path.of(dataFile)
        require(Files.isRegularFile(path)) {
            "Airline data file was not found: $dataFile"
        }

        dataSource.connection.use { connection ->
            val copyManager = CopyManager(connection.unwrap(BaseConnection::class.java))
            Files.newInputStream(path).use { input ->
                copyManager.copyIn(
                    """COPY airlines (iata_code, icao_code, name, alias) FROM STDIN WITH (FORMAT CSV, HEADER TRUE, DELIMITER '^', NULL '')""",
                    input
                )
            }
        }
    }
}
