package com.playlistproject.platform.integration.spotify.dto

data class SpotifySearchResponse(
    val tracks: SpotifyTrackPage
)

data class SpotifyTrackPage(
    val items: List<SpotifyTrackResponse>,
    val total: Int,
    val limit: Int,
    val offset: Int,
    val next: String? = null
)