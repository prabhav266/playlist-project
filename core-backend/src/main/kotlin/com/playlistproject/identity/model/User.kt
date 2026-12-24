package com.playlistproject.identity.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import org.springframework.data.mongodb.core.index.Indexed
import java.time.Instant
import java.util.UUID

@Document(collection = "users")
data class User(
    @Id
    val id: String = UUID.randomUUID().toString(),
    val name: String,

    @Indexed(unique = true)
    val email: String,

    val passwordHash: String,
    val role: UserRole = UserRole.USER,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)