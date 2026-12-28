package com.playlistproject.platform.integration.spotify.dto

import com.fasterxml.jackson.annotation.JsonProperty

data class SpotifyTrackResponse(
    val id: String,
    val name: String,
    val artists: List<SpotifyArtistResponse>,

    @JsonProperty("duration_ms")
    val durationMs: Long,

    val album: SpotifyAlbumResponse? = null,

    @JsonProperty("external_ids")
    val externalIds: SpotifyExternalIdsResponse? = null
)

data class SpotifyArtistResponse(
    val name: String
)

data class SpotifyAlbumResponse(
    val name: String
)

data class SpotifyExternalIdsResponse(
    val isrc: String? = null
)