package com.playlistproject.integration

import com.playlistproject.playlist.model.Playlist
import com.playlistproject.playlist.repository.PlaylistRepository
import com.playlistproject.playlist.repository.PlaylistAtomicUpdater
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Assertions.*
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.mongodb.core.query.Update
import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException
import java.util.UUID

class PlaylistConcurrencyIntegrationTest : IntegrationTestBase() {

    @Autowired
    private lateinit var playlistRepository: PlaylistRepository

    @Autowired
    private lateinit var atomicUpdater: PlaylistAtomicUpdater

    private lateinit var playlist: Playlist

    @BeforeEach
    fun setup() {
        playlist = playlistRepository.insert(
            Playlist(
                id = UUID.randomUUID().toString(),
                name = "Original Playlist",
                description = "Concurrency test",
                ownerId = "test-owner"
            )
        )
    }

    @Test
    fun `valid revision should allow update`() {
        val updated = atomicUpdater.atomicUpdate(
            playlist,
            Update().set("name", "Updated Playlist")
        )

        assertEquals("Updated Playlist", updated.name)
        assertNotEquals(playlist.revision, updated.revision)
    }

    @Test
    fun `stale revision should return conflict`() {
        atomicUpdater.atomicUpdate(
            playlist,
            Update().set("name", "First Update")
        )

        val exception = assertThrows(
            ResponseStatusException::class.java
        ) {
            atomicUpdater.atomicUpdate(
                playlist,
                Update().set("name", "Second Update")
            )
        }

        assertEquals(HttpStatus.CONFLICT, exception.statusCode)
    }

    @Test
    fun `rejected update should not overwrite persisted data`() {
        val updated = atomicUpdater.atomicUpdate(
            playlist,
            Update().set("name", "First Update")
        )

        assertThrows(ResponseStatusException::class.java) {
            atomicUpdater.atomicUpdate(
                playlist,
                Update().set("name", "Rejected Update")
            )
        }

        val persisted = playlistRepository
            .findById(playlist.id).orElseThrow()

        assertEquals("First Update", persisted.name)
        assertEquals(updated.revision, persisted.revision)
    }

    @Test
    fun `deleted playlist should not be resurrected`() {
        playlistRepository.deleteById(playlist.id)

        val exception = assertThrows(
            ResponseStatusException::class.java
        ) {
            atomicUpdater.atomicUpdate(
                playlist,
                Update().set("name", "Resurrected Playlist")
            )
        }

        assertEquals(HttpStatus.CONFLICT, exception.statusCode)
        assertFalse(playlistRepository.existsById(playlist.id))
    }

    @Test
    fun `recreated playlist should reject obsolete revision`() {
        playlistRepository.deleteById(playlist.id)

        val recreated = playlistRepository.insert(
            playlist.copy(
                name = "Recreated Playlist",
                revision = UUID.randomUUID().toString()
            )
        )

        val exception = assertThrows(
            ResponseStatusException::class.java
        ) {
            atomicUpdater.atomicUpdate(
                playlist,
                Update().set("name", "Obsolete Update")
            )
        }

        assertEquals(HttpStatus.CONFLICT, exception.statusCode)

        val persisted = playlistRepository
            .findById(playlist.id).orElseThrow()

        assertEquals(recreated.name, persisted.name)
        assertEquals(recreated.revision, persisted.revision)
    }

    @Test
    fun `incorrect owner should not modify playlist`() {
        val forgedPlaylist = playlist.copy(
            ownerId = "unauthorized-owner"
        )

        val exception = assertThrows(
            ResponseStatusException::class.java
        ) {
            atomicUpdater.atomicUpdate(
                forgedPlaylist,
                Update().set("name", "Unauthorized Update")
            )
        }

        assertEquals(HttpStatus.CONFLICT, exception.statusCode)

        val persisted = playlistRepository
            .findById(playlist.id).orElseThrow()

        assertEquals(playlist.name, persisted.name)
        assertEquals(playlist.ownerId, persisted.ownerId)
        assertEquals(playlist.revision, persisted.revision)
    }
}