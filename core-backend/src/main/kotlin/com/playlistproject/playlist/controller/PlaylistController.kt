package com.playlistproject.playlist.controller

import com.playlistproject.playlist.dto.CreatePlaylistRequest
import com.playlistproject.playlist.model.Playlist
import com.playlistproject.playlist.service.PlaylistService
import org.springframework.web.bind.annotation.*
import org.springframework.http.*
import jakarta.validation.*
import com.playlistproject.playlist.dto.AddTrackRequest

@RestController
@RequestMapping("/api/playlists")

class PlaylistController(private val playlistService: PlaylistService) {
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createPlaylist(@RequestBody @Valid request: CreatePlaylistRequest): Playlist {
    val playlist = Playlist(
        id = request.id,
        name = request.name,
        description = request.description,
        trackIds = request.trackIds
    )

    return playlistService.createPlaylist(playlist)
    }

    @GetMapping("/{id}")
    fun getPlaylist(@PathVariable id: String): Playlist {
    return playlistService.getPlaylistById(id)
    }

    @GetMapping
    fun getAllPlaylists(): List<Playlist> {
        return playlistService.getAllPlaylists()
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deletePlaylist(@PathVariable id: String) {
        playlistService.deletePlaylistById(id)
    }

    @PostMapping("/{playlistId}/tracks")
    fun addTrackToPlaylist(@PathVariable playlistId: String, @RequestBody @Valid request: AddTrackRequest): Playlist {
        return playlistService.addTrackToPlaylist(playlistId, request.trackId)
    }
    @DeleteMapping("/{playlistId}/tracks/{trackId}")
    fun removeTrackFromPlaylist(@PathVariable playlistId: String, @PathVariable trackId: String): Playlist {
        return playlistService.removeTrackFromPlaylist(playlistId, trackId)
    }
}