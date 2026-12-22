package com.playlistproject.playlist.service

import com.playlistproject.playlist.model.Track
import com.playlistproject.playlist.repository.TrackRepository
import org.springframework.stereotype.Service
import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException

@Service
class TrackService(private val trackRepository: TrackRepository){
    fun saveTrack(track: Track): Track {
        return trackRepository.insert(track)
    }
    fun getTrackById(id: String): Track {
        return trackRepository.findById(id).orElseThrow { 
            ResponseStatusException(HttpStatus.NOT_FOUND, "Track not found") 
        }
    }
    fun getAllTracks(): List<Track>{
        return trackRepository.findAll()
    }
    fun deleteTrackById(id: String){
        trackRepository.deleteById(id)
    }
} 