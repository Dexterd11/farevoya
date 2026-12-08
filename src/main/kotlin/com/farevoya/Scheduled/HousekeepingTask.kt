package com.farevoya.Scheduled

import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class HousekeepingTask {
    private val logger = LoggerFactory.getLogger(javaClass)

    @Scheduled(cron = "0 0 3 * * *")
    fun runDailyHousekeeping() {
        logger.info("Daily housekeeping completed")
    }
}
