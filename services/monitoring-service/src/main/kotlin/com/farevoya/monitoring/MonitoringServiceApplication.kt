package com.farevoya.monitoring

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class MonitoringServiceApplication

fun main(args: Array<String>) = runApplication<MonitoringServiceApplication>(*args)
