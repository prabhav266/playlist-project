package com.playlistproject.playlist.repository

import com.playlistproject.playlist.model.Playlist
import org.springframework.data.mongodb.repository.MongoRepository

interface PlaylistRepository : MongoRepository<Playlist, String> {

    fun findAllByOwnerId(ownerId: String): List<Playlist>

    fun findByIdAndOwnerId(id: String, ownerId: String): Playlist?

    fun deleteByIdAndOwnerId(id: String, ownerId: String): Long
}