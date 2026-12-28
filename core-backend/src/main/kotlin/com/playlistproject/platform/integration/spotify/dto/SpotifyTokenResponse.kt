package com.playlistproject.platform.integration.spotify.dto

import com.fasterxml.jackson.annotation.JsonProperty

class SpotifyTokenResponse(

    @JsonProperty("access_token")
    val accessToken: String,

    @JsonProperty("token_type")
    val tokenType: String,

    @JsonProperty("expires_in")
    val expiresIn: Long
)