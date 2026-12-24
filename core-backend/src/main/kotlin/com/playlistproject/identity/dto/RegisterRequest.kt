package com.playlistproject.identity.dto

import jakarta.validation.constraints.*

data class RegisterRequest(
    @field:NotBlank
    val name: String,

    @field:NotBlank
    @field:Email
    val email: String,

    @field:NotBlank
    @field:Size(
        min = 8,
        message = "Password must be at least 8 characters long"
    )
    val password: String
)