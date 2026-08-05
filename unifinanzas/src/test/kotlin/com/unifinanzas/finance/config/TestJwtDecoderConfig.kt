package com.unifinanzas.finance.config

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Primary
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.oauth2.jwt.JwtException

/** Same purpose as in users — see that module's TestJwtDecoderConfig for the full explanation. */
@TestConfiguration
class TestJwtDecoderConfig {

    @Bean
    @Primary
    fun testJwtDecoder(): JwtDecoder = JwtDecoder {
        throw JwtException("Not used in tests — see SecurityMockMvcRequestPostProcessors.jwt()")
    }
}
