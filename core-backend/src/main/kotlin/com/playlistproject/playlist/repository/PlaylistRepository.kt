package com.playlistproject.playlist.repository

import com.playlistproject.playlist.model.Playlist
import org.springframework.data.mongodb.repository.MongoRepository

interface PlaylistRepository : MongoRepository<Playlist, String>
