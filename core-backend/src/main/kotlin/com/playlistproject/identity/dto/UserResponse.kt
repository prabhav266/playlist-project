package com.playlistproject.identity.dto

import com.playlistproject.identity.model.UserRole
import java.time.Instant

data class UserResponse(
    val id: String,
    val name: String,
    val email: String,
    val role: UserRole,
    val createdAt: Instant,
    val updatedAt: Instant
)