package com.playlistproject.playlist.repository
import org.springframework.data.mongodb.repository.MongoRepository
import com.playlistproject.playlist.model.Track
interface TrackRepository : MongoRepository<Track, String>