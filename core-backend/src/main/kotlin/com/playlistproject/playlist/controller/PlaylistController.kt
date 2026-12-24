package com.playlistproject.playlist.controller

import com.playlistproject.playlist.dto.CreatePlaylistRequest
import com.playlistproject.playlist.dto.AddTrackRequest
import com.playlistproject.playlist.dto.ReorderTracksRequest
import com.playlistproject.playlist.dto.UpdatePlaylistRequest
import com.playlistproject.playlist.model.Playlist
import com.playlistproject.playlist.service.PlaylistService
import com.playlistproject.identity.service.AuthService
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*
import org.springframework.http.HttpStatus
import jakarta.validation.Valid

@RestController
@RequestMapping("/api/playlists")
class PlaylistController(
    private val playlistService: PlaylistService,
    private val authService: AuthService
) {

    private fun resolveOwnerId(auth: Authentication): String {
        return authService.getCurrentUser(auth.name).id
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createPlaylist(
        @RequestBody @Valid request: CreatePlaylistRequest,
        auth: Authentication
    ): Playlist {

        val ownerId = resolveOwnerId(auth)

        val playlist = Playlist(
            id = request.id,
            name = request.name,
            description = request.description,
            trackIds = request.trackIds,
            ownerId = ownerId
        )

        return playlistService.createPlaylist(playlist, ownerId)
    }

    @GetMapping("/{id}")
    fun getPlaylist(
        @PathVariable id: String,
        auth: Authentication
    ): Playlist {

        val ownerId = resolveOwnerId(auth)

        return playlistService.getPlaylistById(id, ownerId)
    }

    @GetMapping
    fun getAllPlaylists(
        auth: Authentication
    ): List<Playlist> {

        val ownerId = resolveOwnerId(auth)

        return playlistService.getAllPlaylists(ownerId)
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deletePlaylist(
        @PathVariable id: String,
        auth: Authentication
    ) {

        val ownerId = resolveOwnerId(auth)

        playlistService.deletePlaylistById(id, ownerId)
    }

    @PostMapping("/{playlistId}/tracks")
    fun addTrackToPlaylist(
        @PathVariable playlistId: String,
        @RequestBody @Valid request: AddTrackRequest,
        auth: Authentication
    ): Playlist {

        val ownerId = resolveOwnerId(auth)

        return playlistService.addTrackToPlaylist(
            playlistId,
            request.trackId,
            ownerId
        )
    }

    @PutMapping("/{playlistId}/tracks/order")
    fun reorderTracks(
        @PathVariable playlistId: String,
        @RequestBody @Valid request: ReorderTracksRequest,
        auth: Authentication
    ): Playlist {

        val ownerId = resolveOwnerId(auth)

        return playlistService.reorderTracksInPlaylist(
            playlistId,
            request.trackIds,
            ownerId
        )
    }

    @DeleteMapping("/{playlistId}/tracks/{trackId}")
    fun removeTrackFromPlaylist(
        @PathVariable playlistId: String,
        @PathVariable trackId: String,
        auth: Authentication
    ): Playlist {

        val ownerId = resolveOwnerId(auth)

        return playlistService.removeTrackFromPlaylist(
            playlistId,
            trackId,
            ownerId
        )
    }

    @PatchMapping("/{playlistId}")
    fun updatePlaylistMetadata(
        @PathVariable playlistId: String,
        @RequestBody @Valid request: UpdatePlaylistRequest,
        auth: Authentication
    ): Playlist {

        val ownerId = resolveOwnerId(auth)

        return playlistService.updatePlaylistMetadata(
            playlistId,
            request.name,
            request.description,
            ownerId
        )
    }
}