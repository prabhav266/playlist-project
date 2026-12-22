package com.playlistproject

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class CoreBackendApplication

fun main(args: Array<String>) {
	runApplication<CoreBackendApplication>(*args)
}
