package com.unifinanzas.finance.security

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
    fun `convert builds a ROLE_STUDENT authority from the cognito groups claim`() {
        val authentication = converter.convert(jwtWithGroups(listOf("STUDENT")))

        assertTrue(authentication.authorities.any { it.authority == "ROLE_STUDENT" })
    }

    @Test
    fun `convert returns no authorities when there is no cognito groups claim`() {
        val authentication = converter.convert(jwtWithGroups(null))

        assertTrue(authentication.authorities.isEmpty())
    }

    @Test
    fun `convert keeps the raw Jwt as principal so sub stays available downstream`() {
        val authentication = converter.convert(jwtWithGroups(listOf("STUDENT")))

        val principal = authentication.principal as Jwt
        assertEquals("sub-1", principal.subject)
    }
}
