package com.playlistproject.platform.integration

import com.playlistproject.platform.model.MusicPlatform
import com.playlistproject.platform.model.PlatformTrack
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

class MusicPlatformRegistryTest {

    private class FakeProvider(
        override val platform: MusicPlatform
    ) : MusicPlatformProvider {

        override fun searchTracks(
            query: String,
            limit: Int
        ): List<PlatformTrack> {
            return emptyList()
        }

        override fun getTrack(
            externalId: String
        ): PlatformTrack {
            throw UnsupportedOperationException()
        }
    }

    @Test
    fun `registry returns correct provider`() {
        val spotify = FakeProvider(MusicPlatform.SPOTIFY)
        val registry = MusicPlatformRegistry(listOf(spotify))

        assertSame(
            spotify,
            registry.getProvider(MusicPlatform.SPOTIFY)
        )
    }

    @Test
    fun `registry rejects unsupported platform`() {
        val spotify = FakeProvider(MusicPlatform.SPOTIFY)
        val registry = MusicPlatformRegistry(listOf(spotify))

        assertThrows(IllegalArgumentException::class.java) {
            registry.getProvider(MusicPlatform.YOUTUBE_MUSIC)
        }
    }

    @Test
    fun `registry rejects duplicate providers`() {
        val first = FakeProvider(MusicPlatform.SPOTIFY)
        val second = FakeProvider(MusicPlatform.SPOTIFY)

        assertThrows(IllegalArgumentException::class.java) {
            MusicPlatformRegistry(listOf(first, second))
        }
    }

    @Test
    fun `registry returns all supported platforms`() {
        val spotify = FakeProvider(MusicPlatform.SPOTIFY)
        val youtube = FakeProvider(MusicPlatform.YOUTUBE_MUSIC)

        val registry = MusicPlatformRegistry(
            listOf(spotify, youtube)
        )

        assertEquals(
            setOf(
                MusicPlatform.SPOTIFY,
                MusicPlatform.YOUTUBE_MUSIC
            ),
            registry.getSupportedPlatforms()
        )
    }
}