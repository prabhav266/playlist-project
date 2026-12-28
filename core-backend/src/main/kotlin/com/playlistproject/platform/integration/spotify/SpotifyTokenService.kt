package com.playlistproject.platform.integration.spotify

import com.playlistproject.platform.integration.spotify.dto.SpotifyTokenResponse
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.util.LinkedMultiValueMap
import org.springframework.web.client.RestClient
import java.time.Instant

@Service
class SpotifyTokenService(
    private val spotifyProperties: SpotifyProperties,
    restClientBuilder: RestClient.Builder
) {

    private val restClient = restClientBuilder.build()

    private var accessToken: String? = null

    private var expiresAt: Instant = Instant.EPOCH

    @Synchronized
    fun getAccessToken(): String {

        val cachedToken = accessToken

        if (cachedToken != null &&
            Instant.now().isBefore(expiresAt)
        ) {
            return cachedToken
        }

        return requestNewToken()
    }

    private fun requestNewToken(): String {

        val requestedAt = Instant.now()

        val formData = LinkedMultiValueMap<String, String>()

        formData.add("grant_type", "client_credentials")

        val response = restClient.post()
            .uri(spotifyProperties.tokenUrl)
            .headers {
                it.setBasicAuth(
                    spotifyProperties.clientId,
                    spotifyProperties.clientSecret
                )
            }
            .contentType(
                MediaType.APPLICATION_FORM_URLENCODED
            )
            .body(formData)
            .retrieve()
            .body(SpotifyTokenResponse::class.java)
            ?: throw IllegalStateException(
                "Spotify returned an empty token response"
            )

        check(response.accessToken.isNotBlank())
        check(response.expiresIn > 0)
        check(response.tokenType.equals("Bearer", ignoreCase = true))

        accessToken = response.accessToken

        expiresAt = requestedAt.plusSeconds(
            (response.expiresIn - 60).coerceAtLeast(0)
        )

        return response.accessToken
    }
}