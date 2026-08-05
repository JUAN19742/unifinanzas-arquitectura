package com.unifinanzas.users.security

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.security.oauth2.jwt.Jwt
import java.time.Instant

class CognitoJwtAuthenticationConverterTest {

    private val converter = CognitoJwtAuthenticationConverter()

    private fun jwtWithGroups(groups: List<String>?): Jwt {
        val builder = Jwt.withTokenValue("token")
            .header("alg", "none")
            .claim("sub", "sub-1")
            .issuedAt(Instant.now())
            .expiresAt(Instant.now().plusSeconds(60))
        if (groups != null) builder.claim("cognito:groups", groups)
        return builder.build()
    }

    @Test
    fun `convert builds a ROLE_ADMIN authority when the token has the ADMIN group`() {
        val authentication = converter.convert(jwtWithGroups(listOf("ADMIN")))

        assertTrue(authentication.authorities.any { it.authority == "ROLE_ADMIN" })
    }

    @Test
    fun `convert builds a ROLE_STUDENT authority when the token has the STUDENT group`() {
        val authentication = converter.convert(jwtWithGroups(listOf("STUDENT")))

        assertTrue(authentication.authorities.any { it.authority == "ROLE_STUDENT" })
        assertEquals(1, authentication.authorities.size)
    }

    @Test
    fun `convert returns no authorities when the token has no cognito groups claim at all`() {
        val authentication = converter.convert(jwtWithGroups(null))

        assertTrue(authentication.authorities.isEmpty())
    }

    @Test
    fun `convert keeps the raw Jwt as the principal so sub and other claims stay available downstream`() {
        val authentication = converter.convert(jwtWithGroups(listOf("STUDENT")))

        val principal = authentication.principal as Jwt
        assertEquals("sub-1", principal.subject)
    }
}
