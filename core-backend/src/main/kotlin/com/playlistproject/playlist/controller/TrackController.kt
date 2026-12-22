package com.playlistproject.playlist.controller

import com.playlistproject.playlist.model.Track
import com.playlistproject.playlist.service.TrackService
import org.springframework.web.bind.annotation.*
import org.springframework.http.*
import jakarta.validation.*
@RestController
@RequestMapping("/api/tracks")
class TrackController(private val trackService: TrackService) {
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createTrack(@RequestBody @Valid track: Track): Track{
        return trackService.saveTrack(track)
    }
    @GetMapping("/{id}")
    fun getTrack(@PathVariable id: String): Track?{
        return trackService.getTrackById(id)
    }
    @GetMapping
    fun getAllTracks(): List<Track> {
        return trackService.getAllTracks()
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteTrack(@PathVariable id: String){
        trackService.deleteTrackById(id)
    }
}