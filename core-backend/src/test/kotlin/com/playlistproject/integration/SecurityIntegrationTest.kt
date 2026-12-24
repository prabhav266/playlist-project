package com.playlistproject.integration

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import org.springframework.http.MediaType
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user
import com.playlistproject.identity.repository.UserRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.junit.jupiter.api.Assertions.*
import java.util.UUID
import com.playlistproject.playlist.model.Playlist
import com.playlistproject.playlist.repository.PlaylistRepository
import com.playlistproject.identity.model.User

@AutoConfigureMockMvc
class SecurityIntegrationTest : IntegrationTestBase() {

    @Autowired
    private lateinit var mockMvc: MockMvc
    @Autowired
    private lateinit var userRepository: UserRepository

    @Autowired
    private lateinit var passwordEncoder: PasswordEncoder
    @Autowired
private lateinit var playlistRepository: PlaylistRepository
    @Test
    fun `unauthenticated user cannot access playlists`() {
        mockMvc.perform(get("/api/playlists"))
            .andExpect(status().isUnauthorized)
    }

    @Test
    fun `unauthenticated user cannot access tracks`() {
        mockMvc.perform(get("/api/tracks"))
            .andExpect(status().isUnauthorized)
    }

    @Test
    fun `unauthenticated user cannot access profile`() {
        mockMvc.perform(get("/api/auth/me"))
            .andExpect(status().isUnauthorized)
    }

    @Test
    fun `csrf endpoint should be publicly accessible`() {
        mockMvc.perform(get("/api/auth/csrf"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.token").isNotEmpty)
    }

    @Test
    fun `registration without csrf token should be rejected`() {
        mockMvc.perform(
            post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                        "name": "Security Test",
                        "email": "security@example.com",
                        "password": "TestPassword@2026"
                    }
                    """.trimIndent()
                )
        ).andExpect(status().isForbidden)
    }

    @Test
    fun `login without csrf token should be rejected`() {
        mockMvc.perform(
            post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                        "email": "security@example.com",
                        "password": "TestPassword@2026"
                    }
                    """.trimIndent()
                )
        ).andExpect(status().isForbidden)
    }
    @Test
    fun `authenticated user can read tracks`() {
        mockMvc.perform(
            get("/api/tracks")
                .with(user("test@example.com").roles("USER"))
        ).andExpect(status().isOk)
    }

    @Test
    fun `ordinary user cannot create tracks`() {
        mockMvc.perform(
            post("/api/tracks")
                .with(user("test@example.com").roles("USER"))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                        "id": "rbac-test-track",
                        "title": "Test Track",
                        "artists": ["Test Artist"],
                        "durationMs": 180000,
                        "album": null,
                        "isrc": null
                    }
                    """.trimIndent()
                )
        ).andExpect(status().isForbidden)
    }

    @Test
    fun `ordinary user cannot delete tracks`() {
        mockMvc.perform(
            delete("/api/tracks/rbac-test-track")
                .with(user("test@example.com").roles("USER"))
                .with(csrf())
        ).andExpect(status().isForbidden)
    }

    @Test
    fun `administrator can create and delete tracks`() {
        val trackId = java.util.UUID.randomUUID().toString()

        mockMvc.perform(
            post("/api/tracks")
                .with(user("admin@example.com").roles("ADMIN"))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                        "id": "$trackId",
                        "title": "Admin Test Track",
                        "artists": ["Test Artist"],
                        "durationMs": 180000,
                        "album": null,
                        "isrc": null
                    }
                    """.trimIndent()
                )
        ).andExpect(status().isCreated)

        mockMvc.perform(
            delete("/api/tracks/$trackId")
                .with(user("admin@example.com").roles("ADMIN"))
                .with(csrf())
        ).andExpect(status().isNoContent)

        mockMvc.perform(
            get("/api/tracks/$trackId")
                .with(user("admin@example.com").roles("ADMIN"))
        ).andExpect(status().isNotFound)
    }
    @Test
fun `registration should securely hash password`() {
    val email = "${UUID.randomUUID()}@example.com"
    val password = "TestPassword@2026"

    mockMvc.perform(
        post("/api/auth/register")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(
                """
                {
                    "name": "Test User",
                    "email": "$email",
                    "password": "$password"
                }
                """.trimIndent()
            )
    )
        .andExpect(status().isCreated)
        .andExpect(jsonPath("$.role").value("USER"))
        .andExpect(jsonPath("$.passwordHash").doesNotExist())
        .andExpect(jsonPath("$.password").doesNotExist())

    val savedUser = userRepository.findByEmail(email)!!

    assertNotEquals(password, savedUser.passwordHash)
    assertTrue(savedUser.passwordHash.startsWith("\$argon2id\$"))
    assertTrue(passwordEncoder.matches(password, savedUser.passwordHash))
}

@Test
fun `registration should prevent privilege escalation`() {
    val email = "${UUID.randomUUID()}@example.com"

    mockMvc.perform(
        post("/api/auth/register")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(
                """
                {
                    "name": "Malicious User",
                    "email": "$email",
                    "password": "TestPassword@2026",
                    "role": "ADMIN"
                }
                """.trimIndent()
            )
    )
        .andExpect(status().isCreated)
        .andExpect(jsonPath("$.role").value("USER"))

    assertEquals(
        "USER",
        userRepository.findByEmail(email)!!.role.name
    )
}

@Test
fun `login with incorrect credentials should fail`() {
    mockMvc.perform(
        post("/api/auth/login")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(
                """
                {
                    "email": "nonexistent@example.com",
                    "password": "WrongPassword@2026"
                }
                """.trimIndent()
            )
    ).andExpect(status().isUnauthorized)
}

@Test
fun `registered user should authenticate successfully`() {
    val email = "${UUID.randomUUID()}@example.com"
    val password = "TestPassword@2026"

    mockMvc.perform(
        post("/api/auth/register")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(
                """
                {
                    "name": "Login Test User",
                    "email": "$email",
                    "password": "$password"
                }
                """.trimIndent()
            )
    ).andExpect(status().isCreated)

    mockMvc.perform(
        post("/api/auth/login")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(
                """
                {
                    "email": "$email",
                    "password": "$password"
                }
                """.trimIndent()
            )
    ).andExpect(status().isOk)
}
@Test
fun `users cannot access or modify another users playlist`() {

    val owner = userRepository.insert(
        User(
            name = "Playlist Owner",
            email = "${UUID.randomUUID()}@example.com",
            passwordHash = passwordEncoder.encode("TestPassword@2026")!!
        )
    )

    val attacker = userRepository.insert(
        User(
            name = "Unauthorized User",
            email = "${UUID.randomUUID()}@example.com",
            passwordHash = passwordEncoder.encode("TestPassword@2026")!!
        )
    )

    val playlist = playlistRepository.insert(
        Playlist(
            id = UUID.randomUUID().toString(),
            name = "Private Playlist",
            description = "Ownership test",
            ownerId = owner.id
        )
    )

    val path = "/api/playlists/${playlist.id}"

    // Owner can access their playlist
    mockMvc.perform(
        get(path)
            .with(user(owner.email).roles("USER"))
    ).andExpect(status().isOk)

    // Another user cannot read it
    mockMvc.perform(
        get(path)
            .with(user(attacker.email).roles("USER"))
    ).andExpect(status().isNotFound)

    // Another user cannot modify metadata
    mockMvc.perform(
        patch(path)
            .with(user(attacker.email).roles("USER"))
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content("""{"name":"Hijacked Playlist"}""")
    ).andExpect(status().isNotFound)

    // Another user cannot add tracks
    mockMvc.perform(
        post("$path/tracks")
            .with(user(attacker.email).roles("USER"))
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content("""{"trackId":"unauthorized-track"}""")
    ).andExpect(status().isNotFound)

    // Another user cannot reorder tracks
    mockMvc.perform(
        put("$path/tracks/order")
            .with(user(attacker.email).roles("USER"))
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content("""{"trackIds":[]}""")
    ).andExpect(status().isNotFound)

    // Another user cannot remove tracks
    mockMvc.perform(
        delete("$path/tracks/unauthorized-track")
            .with(user(attacker.email).roles("USER"))
            .with(csrf())
    ).andExpect(status().isNotFound)

    // Another user cannot delete the playlist
    mockMvc.perform(
        delete(path)
            .with(user(attacker.email).roles("USER"))
            .with(csrf())
    ).andExpect(status().isNotFound)

    // Verify persisted data remains unchanged
    val persisted = playlistRepository
        .findById(playlist.id)
        .orElseThrow()

    assertEquals(playlist.name, persisted.name)
    assertEquals(playlist.ownerId, persisted.ownerId)
    assertEquals(playlist.revision, persisted.revision)
    assertEquals(playlist.trackIds, persisted.trackIds)
}
}