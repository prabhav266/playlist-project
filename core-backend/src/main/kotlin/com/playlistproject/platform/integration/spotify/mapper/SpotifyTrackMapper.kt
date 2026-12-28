package com.playlistproject.platform.integration.spotify.mapper

import com.playlistproject.platform.integration.spotify.dto.SpotifyTrackResponse
import com.playlistproject.platform.model.MusicPlatform
import com.playlistproject.platform.model.PlatformTrack

object SpotifyTrackMapper {

    fun toPlatformTrack(
        track: SpotifyTrackResponse
    ): PlatformTrack {

        return PlatformTrack(
            platform = MusicPlatform.SPOTIFY,
            externalId = track.id,
            title = track.name,
            artists = track.artists.map { it.name },
            durationMs = track.durationMs,
            album = track.album?.name,
            isrc = track.externalIds?.isrc
        )
    }
}