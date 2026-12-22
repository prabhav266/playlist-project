package com.playlistproject.playlist.service

import com.playlistproject.playlist.model.Playlist
import com.playlistproject.playlist.repository.PlaylistRepository
import com.playlistproject.playlist.model.Track
import com.playlistproject.playlist.repository.TrackRepository
import org.springframework.stereotype.Service
import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException
import java.time.Instant

@Service
class PlaylistService(
    private val playlistRepository: PlaylistRepository,
    private val trackRepository: TrackRepository
) {
    fun createPlaylist(playlist: Playlist): Playlist {
        for (trackId in playlist.trackIds) {
            if (!trackRepository.existsById(trackId)) {
                throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Track with ID $trackId does not exist")
            }
        }
        return playlistRepository.insert(playlist)
    }
    fun getPlaylistById(id: String): Playlist {
        return playlistRepository.findById(id).orElseThrow { 
            ResponseStatusException(HttpStatus.NOT_FOUND, "Playlist not found") 
        }
    }
    fun getAllPlaylists(): List<Playlist> {
        return playlistRepository.findAll()
    }
    fun deletePlaylistById(id: String) {
        getPlaylistById(id) // Ensure the playlist exists before attempting to delete
        playlistRepository.deleteById(id)
    }
    fun addTrackToPlaylist(playlistId: String, trackId: String): Playlist {
        val playlist = getPlaylistById(playlistId)
        if (!trackRepository.existsById(trackId)) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Track with ID $trackId does not exist")
        }
        val updatedPlaylist = playlist.copy(
            trackIds = playlist.trackIds + trackId,
            updatedAt = Instant.now()   
        )
        return playlistRepository.save(updatedPlaylist)
    }
    fun removeTrackFromPlaylist(playlistId: String, trackId: String): Playlist {
        val playlist = getPlaylistById(playlistId)
        if (!playlist.trackIds.contains(trackId)) {
            throw ResponseStatusException(HttpStatus.NOT_FOUND, "Track with ID $trackId is not in the playlist")
        }
        val updatedPlaylist = playlist.copy(
            trackIds = playlist.trackIds - trackId,
            updatedAt = Instant.now()   
        )
        return playlistRepository.save(updatedPlaylist)
    }
    fun reorderTracksInPlaylist(playlistId: String, newOrder: List<String>): Playlist {
        val playlist = getPlaylistById(playlistId)
        val originalCounts = playlist.trackIds.groupingBy { it }.eachCount()
        val newCounts = newOrder.groupingBy { it }.eachCount()
        if (originalCounts != newCounts) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "New order must contain the same tracks as the current playlist")
        }
        val updatedPlaylist = playlist.copy(
            trackIds = newOrder,
            updatedAt = Instant.now()   
        )
        return playlistRepository.save(updatedPlaylist)
    }

    fun updatePlaylistMetadata(playlistId: String, name: String?, description: String?): Playlist {
        val playlist = getPlaylistById(playlistId)
        name?.let {
            if (it.isBlank()) {
                throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Playlist name cannot be blank")
            }
        }
        val updatedPlaylist = playlist.copy(
            name = name ?: playlist.name,
            description = description ?: playlist.description,
            updatedAt = Instant.now()   
        )
        return playlistRepository.save(updatedPlaylist)
    }

}