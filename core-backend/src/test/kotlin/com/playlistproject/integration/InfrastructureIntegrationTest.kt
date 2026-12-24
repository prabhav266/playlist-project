package com.playlistproject.integration

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.redis.connection.RedisConnectionFactory
import org.bson.Document

class InfrastructureIntegrationTest : IntegrationTestBase() {

    @Autowired
    private lateinit var mongoTemplate: MongoTemplate

    @Autowired
    private lateinit var redisConnectionFactory: RedisConnectionFactory

    @Test
    fun `MongoDB connection should be available`() {
        val result = mongoTemplate.executeCommand(
            Document("ping", 1)
        )

        assertEquals(1.0, result.getDouble("ok"))
    }

    @Test
    fun `Redis connection should be available`() {
        redisConnectionFactory.connection.use { connection ->
            assertEquals("PONG", connection.ping())
        }
    }
}