package com.playlistproject.platform.integration.spotify

import com.playlistproject.platform.integration.MusicPlatformProvider
import com.playlistproject.platform.integration.spotify.dto.SpotifySearchResponse
import com.playlistproject.platform.integration.spotify.dto.SpotifyTrackResponse
import com.playlistproject.platform.integration.spotify.mapper.SpotifyTrackMapper
import com.playlistproject.platform.model.MusicPlatform
import com.playlistproject.platform.model.PlatformTrack
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient

@Component
class SpotifyProvider(
    private val spotifyProperties: SpotifyProperties,
    private val tokenService: SpotifyTokenService,
    restClientBuilder: RestClient.Builder
) : MusicPlatformProvider {

    override val platform = MusicPlatform.SPOTIFY

    private val restClient = restClientBuilder
        .baseUrl(spotifyProperties.apiBaseUrl)
        .build()

    override fun searchTracks(
        query: String,
        limit: Int
    ): List<PlatformTrack> {

        require(query.isNotBlank()) {
            "Search query cannot be empty"
        }

        require(limit in 1..5) {
            "Search limit must be between 1 and 5"
        }

        val response = restClient.get()
            .uri(
                "/search?q={query}&type=track&limit={limit}&market=IN",
                query,
                limit
            )
            .headers {
                it.setBearerAuth(tokenService.getAccessToken())
            }
            .retrieve()
            .body(SpotifySearchResponse::class.java)
            ?: throw IllegalStateException(
                "Spotify returned an empty search response"
            )

        return response.tracks.items.map {
            SpotifyTrackMapper.toPlatformTrack(it)
        }
    }

    override fun getTrack(
        externalId: String
    ): PlatformTrack {

        require(externalId.matches(Regex("[A-Za-z0-9]{22}"))) {
            "Invalid Spotify track ID"
        }

        val response = restClient.get()
            .uri("/tracks/{id}", externalId)
            .headers {
                it.setBearerAuth(tokenService.getAccessToken())
            }
            .retrieve()
            .body(SpotifyTrackResponse::class.java)
            ?: throw IllegalStateException(
                "Spotify returned an empty track response"
            )

        return SpotifyTrackMapper.toPlatformTrack(response)
    }
}