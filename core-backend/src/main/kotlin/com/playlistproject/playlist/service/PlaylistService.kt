package com.playlistproject.playlist.service

import com.playlistproject.playlist.model.Playlist
import com.playlistproject.playlist.repository.PlaylistRepository
import com.playlistproject.playlist.model.Track
import com.playlistproject.playlist.repository.TrackRepository
import org.springframework.stereotype.Service
import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException
import java.time.Instant
import java.util.UUID
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.FindAndModifyOptions
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.data.mongodb.core.query.Query
import org.springframework.data.mongodb.core.query.Update
import com.playlistproject.playlist.repository.PlaylistAtomicUpdater

@Service
class PlaylistService(
    private val playlistRepository: PlaylistRepository,
    private val trackRepository: TrackRepository,
    private val playlistAtomicUpdater: PlaylistAtomicUpdater
) {
    fun createPlaylist(playlist: Playlist, ownerId: String): Playlist {
        for (trackId in playlist.trackIds) {
            if (!trackRepository.existsById(trackId)) {
                throw ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Track with ID $trackId does not exist"
                )
            }
        }

        val ownedPlaylist = playlist.copy(ownerId = ownerId)

        return playlistRepository.insert(ownedPlaylist)
    }
    fun getPlaylistById(id: String, ownerId: String): Playlist {
        return playlistRepository.findByIdAndOwnerId(id, ownerId)
            ?: throw ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Playlist not found"
            )
    }
    fun getAllPlaylists(ownerId: String): List<Playlist> {
        return playlistRepository.findAllByOwnerId(ownerId)
    }
    fun deletePlaylistById(id: String, ownerId: String) {
        playlistRepository.deleteByIdAndOwnerId(id, ownerId).takeIf { it > 0 }
            ?: throw ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Playlist not found"
            )
        
    }
    fun addTrackToPlaylist(playlistId: String, trackId: String, ownerId: String): Playlist {
        val playlist = getPlaylistById(playlistId, ownerId)
        if (!trackRepository.existsById(trackId)) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Track with ID $trackId does not exist")
        }
        val update = Update()
            .set("trackIds", playlist.trackIds + trackId)

        return playlistAtomicUpdater.atomicUpdate(playlist, update)
    }
    fun removeTrackFromPlaylist(
        playlistId: String,
        trackId: String,
        ownerId: String
    ): Playlist {

        val playlist = getPlaylistById(playlistId, ownerId)

        if (!playlist.trackIds.contains(trackId)) {
            throw ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Track with ID $trackId is not in the playlist"
            )
        }

        val update = Update()
            .set("trackIds", playlist.trackIds - trackId)

        return playlistAtomicUpdater.atomicUpdate(playlist, update)
    }
    fun reorderTracksInPlaylist(
    playlistId: String,
    newOrder: List<String>,
    ownerId: String
): Playlist {

    val playlist = getPlaylistById(playlistId, ownerId)

    val originalCounts = playlist.trackIds.groupingBy { it }.eachCount()
    val newCounts = newOrder.groupingBy { it }.eachCount()

    if (originalCounts != newCounts) {
        throw ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "New order must contain the same tracks as the current playlist"
        )
    }

    val update = Update()
        .set("trackIds", newOrder)

    return playlistAtomicUpdater.atomicUpdate(playlist, update)
}

    fun updatePlaylistMetadata(
    playlistId: String,
    name: String?,
    description: String?,
    ownerId: String
): Playlist {

    val playlist = getPlaylistById(playlistId, ownerId)

    name?.let {
        if (it.isBlank()) {
            throw ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Playlist name cannot be blank"
            )
        }
    }

    val update = Update()
        .set("name", name ?: playlist.name)
        .set("description", description ?: playlist.description)

    return playlistAtomicUpdater.atomicUpdate(playlist, update)
}
   

}