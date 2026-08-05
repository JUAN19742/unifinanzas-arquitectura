package com.unifinanzas.users.controller

import com.unifinanzas.users.dto.UserResponse
import com.unifinanzas.users.service.UserService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.security.oauth2.jwt.Jwt
import java.time.Instant
import java.time.LocalDateTime

class UserControllerTest {

    private val userService: UserService = mock()
    private val controller = UserController(userService)

    private fun jwt(sub: String, email: String? = null, username: String? = null): Jwt {
        val builder = Jwt.withTokenValue("token")
            .header("alg", "none")
            .claim("sub", sub)
            .issuedAt(Instant.now())
            .expiresAt(Instant.now().plusSeconds(60))
        email?.let { builder.claim("email", it) }
        username?.let { builder.claim("username", it) }
        return builder.build()
    }

    @Test
    fun `me extracts sub, email and username from the token and delegates to the service`() {
        val response = UserResponse(1L, "sub-1", "a@b.com", "Ana", LocalDateTime.now(), true)
        whenever(userService.getOrCreateProfile("sub-1", "a@b.com", "Ana")).thenReturn(response)

        val result = controller.me(jwt("sub-1", email = "a@b.com", username = "Ana"))

        assertEquals(response, result)
        verify(userService).getOrCreateProfile("sub-1", "a@b.com", "Ana")
    }

    @Test
    fun `me falls back to sub as the name when the token has no username or name claim`() {
        val response = UserResponse(2L, "sub-2", null, "sub-2", LocalDateTime.now(), true)
        whenever(userService.getOrCreateProfile("sub-2", null, "sub-2")).thenReturn(response)

        controller.me(jwt("sub-2"))

        verify(userService).getOrCreateProfile("sub-2", null, "sub-2")
    }
}
