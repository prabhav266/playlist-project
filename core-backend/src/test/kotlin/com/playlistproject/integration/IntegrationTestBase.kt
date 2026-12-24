package com.playlistproject.integration

import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.mongodb.MongoDBContainer
import org.testcontainers.containers.GenericContainer
import org.testcontainers.utility.DockerImageName

@SpringBootTest
abstract class IntegrationTestBase {

    companion object {

        private val mongo = MongoDBContainer(
            DockerImageName.parse("mongo:8")
        )

        private val redis = GenericContainer<Nothing>(
            DockerImageName.parse("redis:8")
        ).apply {
            withExposedPorts(6379)
        }

        init {
            mongo.start()
            redis.start()
        }

        @JvmStatic
        @DynamicPropertySource
        fun configureProperties(registry: DynamicPropertyRegistry) {

            registry.add("spring.mongodb.uri") {
                mongo.replicaSetUrl
            }

            registry.add("spring.data.redis.host") {
                redis.host
            }

            registry.add("spring.data.redis.port") {
                redis.getMappedPort(6379)
            }
        }
    }
}