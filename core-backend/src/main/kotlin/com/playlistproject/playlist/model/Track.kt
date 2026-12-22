package com.playlistproject.playlist.model
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import jakarta.validation.constraints.*
@Document(collection = "tracks")
data class Track(
    @Id
    val id: String,
    @NotBlank
    val title: String,
    @NotEmpty
    val artists: List<String>,
    @Positive
    val durationMs: Long,
    val album: String?,
    val isrc: String?
)