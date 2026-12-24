package com.playlistproject.identity.controller

import com.playlistproject.identity.service.AuthService
import com.playlistproject.identity.dto.RegisterRequest
import com.playlistproject.identity.dto.UserResponse
import org.springframework.web.bind.annotation.*
import org.springframework.http.HttpStatus
import jakarta.validation.Valid
import com.playlistproject.identity.dto.LoginRequest
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.context.SecurityContextRepository
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy
import org.springframework.security.web.csrf.CsrfToken
import org.springframework.security.core.Authentication



@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val authService: AuthService,
    private val securityContextRepository: SecurityContextRepository,
    private val sessionAuthenticationStrategy: SessionAuthenticationStrategy
) {

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    fun registerUser(@RequestBody @Valid request: RegisterRequest): UserResponse {
        return authService.register(request)
    }

    @PostMapping("/login")
    fun loginUser(
        @RequestBody @Valid request: LoginRequest,
        httpServletRequest: HttpServletRequest,
        httpServletResponse: HttpServletResponse
    ): Map<String, String> {

        val authentication = authService.login(request)

        sessionAuthenticationStrategy.onAuthentication(
            authentication,
            httpServletRequest,
            httpServletResponse
        )

        val context = SecurityContextHolder.createEmptyContext()
        context.authentication = authentication

        SecurityContextHolder.setContext(context)

        securityContextRepository.saveContext(
            context,
            httpServletRequest,
            httpServletResponse
        )

        return mapOf("message" to "Login successful")
    } 
    @GetMapping("/csrf")
    fun getCsrfToken(csrfToken: CsrfToken): Map<String, String> {
        return mapOf(
            "token" to csrfToken.token,
            "headerName" to csrfToken.headerName,
            "parameterName" to csrfToken.parameterName
        )
    } 
    @GetMapping("/me") 
    fun getCurrentUser(auth: Authentication): UserResponse {
        val email = auth.name
        return authService.getCurrentUser(email)
    }
}