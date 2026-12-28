package com.playlistproject.platform.integration.spotify

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "spotify")
class SpotifyProperties(
    val clientId: String,
    val clientSecret: String,
    val redirectUri: String,
    val apiBaseUrl: String,
    val authorizationUrl: String,
    val tokenUrl: String
)