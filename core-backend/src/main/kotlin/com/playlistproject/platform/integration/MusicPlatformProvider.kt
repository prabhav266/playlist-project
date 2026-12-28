package com.playlistproject.platform.integration

import com.playlistproject.platform.model.MusicPlatform
import com.playlistproject.platform.model.PlatformTrack

interface MusicPlatformProvider {
    
    val platform: MusicPlatform

    fun searchTracks(
        query: String, 
        limit: Int = 10
        ): List<PlatformTrack>
    
    fun getTrack(
        externalId: String
        ): PlatformTrack   
}