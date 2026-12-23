package com.playlistproject.playlist.dto

import jakarta.validation.constraints.NotBlank

data class AddTrackRequest(
    @field:NotBlank
    val trackId: String
)