package com.playlistproject

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

@SpringBootApplication
@ConfigurationPropertiesScan
class CoreBackendApplication

fun main(args: Array<String>) {
    runApplication<CoreBackendApplication>(*args)
}