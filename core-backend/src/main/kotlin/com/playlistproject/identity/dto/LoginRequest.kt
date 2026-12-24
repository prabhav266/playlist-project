package com.playlistproject.identity.dto

import jakarta.validation.constraints.*

data class LoginRequest(
    @field:NotBlank
    @field:Email
    val email: String,

    @field:NotBlank
    val password: String
)