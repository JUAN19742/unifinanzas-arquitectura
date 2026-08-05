package com.unifinanzas.users.config

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Primary
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.oauth2.jwt.JwtException

/**
 * Replaces the real JwtDecoder (which would otherwise try to fetch Cognito's
 * public keys over the network at context startup) with a stub. Tests never
 * decode a real token string — they inject an already-authenticated Jwt
 * directly via SecurityMockMvcRequestPostProcessors.jwt(), so this bean only
 * needs to exist to satisfy Spring's wiring; it is never actually invoked.
 */
@TestConfiguration
class TestJwtDecoderConfig {

    @Bean
    @Primary
    fun testJwtDecoder(): JwtDecoder = JwtDecoder {
        throw JwtException("Not used in tests — see SecurityMockMvcRequestPostProcessors.jwt()")
    }
}
