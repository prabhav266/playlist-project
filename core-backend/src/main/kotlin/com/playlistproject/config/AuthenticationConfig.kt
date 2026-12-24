package com.playlistproject.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.authentication.dao.DaoAuthenticationProvider
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.ProviderManager
import org.springframework.security.web.context.SecurityContextRepository
import org.springframework.security.web.context.HttpSessionSecurityContextRepository
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy
import org.springframework.security.web.csrf.CsrfTokenRepository
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository
import org.springframework.security.web.csrf.CsrfAuthenticationStrategy
import org.springframework.security.web.authentication.session.CompositeSessionAuthenticationStrategy

@Configuration
class AuthenticationConfig(
    private val userDetailsService: UserDetailsService,
    private val passwordEncoder: PasswordEncoder
) {

    @Bean
    fun authenticationProvider(): DaoAuthenticationProvider {
        val authProvider = DaoAuthenticationProvider(userDetailsService)
        authProvider.setPasswordEncoder(passwordEncoder)
        return authProvider
    }
    @Bean
    fun authenticationManager(
        authenticationProvider: DaoAuthenticationProvider
    ): AuthenticationManager {
        return ProviderManager(authenticationProvider)
    }
    @Bean
    fun securityContextRepository(): SecurityContextRepository {
        return HttpSessionSecurityContextRepository()
    }
    @Bean
    fun sessionAuthenticationStrategy(
        csrfTokenRepository: CsrfTokenRepository
    ): SessionAuthenticationStrategy {

        val sessionFixationStrategy = ChangeSessionIdAuthenticationStrategy()
        val csrfStrategy = CsrfAuthenticationStrategy(csrfTokenRepository)

        return CompositeSessionAuthenticationStrategy(
            listOf(sessionFixationStrategy, csrfStrategy)
            
        )
    }
    @Bean
    fun csrfTokenRepository(): CsrfTokenRepository {
        return HttpSessionCsrfTokenRepository()
    }
}