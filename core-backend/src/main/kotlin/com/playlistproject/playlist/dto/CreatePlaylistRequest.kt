package com.playlistproject.playlist.dto

import jakarta.validation.constraints.NotBlank

data class CreatePlaylistRequest(
    @field:NotBlank
    val id: String,
    @field:NotBlank
    val name: String,
    val description: String? = null,
    val trackIds: List<String> = emptyList()
)