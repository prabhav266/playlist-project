package com.playlistproject.integration

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import java.net.CookieManager
import java.net.CookiePolicy
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.util.UUID
import tools.jackson.databind.ObjectMapper

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class SessionLifecycleIntegrationTest : IntegrationTestBase() {

    @LocalServerPort
    private var port: Int = 0

    private val cookieManager = CookieManager(
        null,
        CookiePolicy.ACCEPT_ALL
    )

    private val client = HttpClient.newBuilder()
        .cookieHandler(cookieManager)
        .build()

    private val objectMapper = ObjectMapper()

    private fun request(
        path: String,
        method: String = "GET",
        body: String? = null,
        csrfToken: String? = null
    ): HttpResponse<String> {

        val builder = HttpRequest.newBuilder()
            .uri(URI.create("http://localhost:$port$path"))
            .header("Content-Type", "application/json")

        csrfToken?.let {
            builder.header("X-CSRF-TOKEN", it)
        }

        builder.method(
            method,
            if (body == null)
                HttpRequest.BodyPublishers.noBody()
            else
                HttpRequest.BodyPublishers.ofString(body)
        )

        return client.send(
            builder.build(),
            HttpResponse.BodyHandlers.ofString()
        )
    }

    private fun getCsrfToken(): String {
        val response = request("/api/auth/csrf")

        assertEquals(200, response.statusCode())

        return objectMapper.readTree(response.body())
            .get("token").asText()
    }

    private fun getSessionCookie(): String {
        return cookieManager.cookieStore.cookies
            .first { it.name == "PLAYLIST_SESSION" }
            .value
    }

    @Test
    fun `complete authentication session lifecycle`() {

        val email = "${UUID.randomUUID()}@example.com"
        val password = "TestPassword@2026"

        val csrfBeforeLogin = getCsrfToken()

        val registration = request(
            "/api/auth/register",
            "POST",
            """
            {
                "name": "Session Test User",
                "email": "$email",
                "password": "$password"
            }
            """.trimIndent(),
            csrfBeforeLogin
        )

        assertEquals(201, registration.statusCode())

        val oldSession = getSessionCookie()

        val login = request(
            "/api/auth/login",
            "POST",
            """
            {
                "email": "$email",
                "password": "$password"
            }
            """.trimIndent(),
            csrfBeforeLogin
        )

        assertEquals(200, login.statusCode())

        val authenticatedSession = getSessionCookie()

        // Session fixation protection
        assertNotEquals(oldSession, authenticatedSession)

        // Authenticated session continuity
        val profile = request("/api/auth/me")

        assertEquals(200, profile.statusCode())

        assertEquals(
            email,
            objectMapper.readTree(profile.body())
                .get("email").asText()
        )

        assertEquals(
            200,
            request("/api/playlists").statusCode()
        )

        // Logout without CSRF must fail
        assertEquals(
            403,
            request("/api/auth/logout", "POST").statusCode()
        )

        val csrfAfterLogin = getCsrfToken()

        // Valid logout
        val logout = request(
            "/api/auth/logout",
            "POST",
            csrfToken = csrfAfterLogin
        )

        assertEquals(204, logout.statusCode())

        // Session must no longer authenticate
        assertEquals(
            401,
            request("/api/auth/me").statusCode()
        )

        // Replay the invalidated session cookie
        val replayRequest = HttpRequest.newBuilder()
            .uri(URI.create("http://localhost:$port/api/auth/me"))
            .header(
                "Cookie",
                "PLAYLIST_SESSION=$authenticatedSession"
            )
            .GET()
            .build()

        val replayResponse = HttpClient.newHttpClient().send(
            replayRequest,
            HttpResponse.BodyHandlers.ofString()
        )

        assertEquals(401, replayResponse.statusCode())
    }
}