package com.playlistproject.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.context.SecurityContextRepository
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.http.HttpMethod
import org.springframework.security.web.csrf.CsrfTokenRepository
import jakarta.servlet.http.HttpServletResponse

@Configuration
class SecurityConfig(
    private val securityContextRepository: SecurityContextRepository,
    private val csrfTokenRepository: CsrfTokenRepository
) {
    
    @Bean
    fun filterChain(http: HttpSecurity): SecurityFilterChain {
        http
        .securityContext {
            it.securityContextRepository(securityContextRepository)
            it.requireExplicitSave(true)
        }
        .sessionManagement {
            it.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
        }
        .authorizeHttpRequests {
            it.requestMatchers(
                HttpMethod.POST,
                "/api/auth/register",
                "/api/auth/login"
            ).permitAll()

            it.requestMatchers(
                HttpMethod.GET,
                "/api/auth/csrf",
                "/actuator/health"
            ).permitAll()

            it.requestMatchers("/api/admin/**").hasRole("ADMIN")
            it.requestMatchers(HttpMethod.POST, "/api/tracks")
                .hasRole("ADMIN")

            it.requestMatchers(HttpMethod.DELETE, "/api/tracks/**")
                .hasRole("ADMIN")
            it.anyRequest().authenticated()
        }
        .csrf {
            it.csrfTokenRepository(csrfTokenRepository)
        }
        .exceptionHandling {
            it.authenticationEntryPoint { _, response, _ ->
                response.status = HttpServletResponse.SC_UNAUTHORIZED
                response.contentType = "application/json"
                response.writer.write(
            """{"error":"Unauthorized","message":"Authentication required"}"""
                )
            }

            it.accessDeniedHandler { _, response, _ ->
                response.status = HttpServletResponse.SC_FORBIDDEN
                response.contentType = "application/json"
                response.writer.write(
                    """{"error":"Forbidden","message":"Access denied"}"""
                )
            }
        }
        .logout {
            it.logoutUrl("/api/auth/logout")
            it.invalidateHttpSession(true)
            it.clearAuthentication(true)
            it.deleteCookies("PLAYLIST_SESSION")

            it.logoutSuccessHandler { _, response, _ ->
                response.status = HttpServletResponse.SC_NO_CONTENT
            }
        }
        return http.build()
    }
}