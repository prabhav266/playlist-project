package com.playlistproject.playlist.repository

import com.playlistproject.playlist.model.Playlist
import org.springframework.stereotype.Component
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.FindAndModifyOptions
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.data.mongodb.core.query.Query
import org.springframework.data.mongodb.core.query.Update
import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException
import java.time.Instant
import java.util.UUID

@Component
class PlaylistAtomicUpdater(
    private val mongoTemplate: MongoTemplate
) {

    fun atomicUpdate(
        playlist: Playlist,
        update: Update
    ): Playlist {

        val query = Query(
            Criteria.where("_id").`is`(playlist.id)
                .and("ownerId").`is`(playlist.ownerId)
                .and("revision").`is`(playlist.revision)
        )

        update.set("revision", UUID.randomUUID().toString())
        update.set("updatedAt", Instant.now())

        val options = FindAndModifyOptions.options()
            .returnNew(true)
            .upsert(false)

        return mongoTemplate.findAndModify(
            query,
            update,
            options,
            Playlist::class.java
        ) ?: throw ResponseStatusException(
            HttpStatus.CONFLICT,
            "Playlist has been modified or deleted by another process"
        )
    }
}