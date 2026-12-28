package com.playlistproject.platform.integration

import com.playlistproject.platform.model.MusicPlatform
import org.springframework.stereotype.Component

@Component
class MusicPlatformRegistry(
    providers: List<MusicPlatformProvider>
) {

    private val providerMap = providers.associateBy {
        it.platform
    }

    init {
        require(providerMap.size == providers.size) {
            "Duplicate music platform providers detected"
        }
    }

    fun getProvider(
        platform: MusicPlatform
    ): MusicPlatformProvider {
        return providerMap[platform]
            ?: throw IllegalArgumentException(
                "Unsupported music platform: $platform"
            )
    }

    fun getSupportedPlatforms(): Set<MusicPlatform> {
        return providerMap.keys.toSet()
    }
}