package com.playlistproject.identity.service

import com.playlistproject.identity.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.security.crypto.password.PasswordEncoder
import com.playlistproject.identity.dto.RegisterRequest
import com.playlistproject.identity.dto.UserResponse
import com.playlistproject.identity.model.User
import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException
import java.util.Locale
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.Authentication
import com.playlistproject.identity.dto.LoginRequest

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val authenticationManager: AuthenticationManager
) {
    fun register(request: RegisterRequest): UserResponse {
        // Check if user already exists
        val normalizedEmail = request.email.trim().lowercase(Locale.ROOT)
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "User already exists")
        }

        // Encode the password
        val passwordHash = passwordEncoder.encode(request.password)
            ?: throw IllegalStateException("Password hashing failed")

        // Create a new user
        val user = User(
            name = request.name,
            email = request.email,
            passwordHash = passwordHash
        )

        // Save the user
        val savedUser = userRepository.save(user)

        // Return the user response
        return UserResponse(
            id = savedUser.id,
            name = savedUser.name,
            email = savedUser.email,
            role = savedUser.role,
            createdAt = savedUser.createdAt,
            updatedAt = savedUser.updatedAt
        )
    }
    fun login(request: LoginRequest): Authentication {
        val normalizedEmail = request.email.trim().lowercase(Locale.ROOT)

        val authenticationToken = UsernamePasswordAuthenticationToken(
            normalizedEmail,
            request.password
        )

        return authenticationManager.authenticate(authenticationToken)
    }
    fun getCurrentUser(email: String): UserResponse {
        val normalizedEmail = email.trim().lowercase(Locale.ROOT)
        val user = userRepository.findByEmail(normalizedEmail)
            ?: throw ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "User account no longer exists"
            )

        return UserResponse(
            id = user.id,
            name = user.name,
            email = user.email,
            role = user.role,
            createdAt = user.createdAt,
            updatedAt = user.updatedAt
        )
    }
}