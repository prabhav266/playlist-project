package com.playlistproject.playlist.model
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import jakarta.validation.constraints.*
import java.time.Instant
import java.util.UUID

@Document(collection = "playlists")
data class Playlist(
    @Id
    val id: String,
    @NotBlank
    val name: String,
    val description: String?,
    val trackIds: List<String> = emptyList(),
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now(),
    val ownerId: String,
    val revision: String = UUID.randomUUID().toString()
)