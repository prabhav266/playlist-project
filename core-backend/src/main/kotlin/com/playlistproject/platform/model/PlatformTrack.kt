package com.playlistproject.platform.model



data class PlatformTrack(
    val platform: MusicPlatform,
    val externalId: String,
    val title: String,
    val artists: List<String>,
    val durationMs: Long?,
    val album: String?=null,
    val isrc: String?=null
)
