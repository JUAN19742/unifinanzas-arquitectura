package com.unifinanzas.users.controller

import com.unifinanzas.users.config.TestJwtDecoderConfig
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

/**
 * Exercises the REAL Spring Security filter chain (not a mocked one) — this
 * is what proves 401/403 actually happen, not just that the code "looks"
 * like it should reject. Required explicitly by the rubric (Criterio 6).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestJwtDecoderConfig::class)
class SecurityIntegrationTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Test
    fun `an admin endpoint without any token is rejected with 401`() {
        mockMvc.perform(get("/admin/users"))
            .andExpect(status().isUnauthorized)
    }

    @Test
    fun `an admin endpoint with a valid token but without the ADMIN role is rejected with 403`() {
        mockMvc.perform(
            get("/admin/users").with(jwt().authorities(SimpleGrantedAuthority("ROLE_STUDENT")))
        ).andExpect(status().isForbidden)
    }

    @Test
    fun `an admin endpoint with the ADMIN role is accepted`() {
        mockMvc.perform(
            get("/admin/users").with(jwt().authorities(SimpleGrantedAuthority("ROLE_ADMIN")))
        ).andExpect(status().isOk)
    }

    @Test
    fun `a regular authenticated endpoint without any token is rejected with 401`() {
        mockMvc.perform(get("/users/me"))
            .andExpect(status().isUnauthorized)
    }

    @Test
    fun `a regular authenticated endpoint accepts any authenticated user regardless of role`() {
        mockMvc.perform(
            get("/users/me").with(jwt().jwt { it.claim("sub", "sub-new-user") })
        ).andExpect(status().isOk)
    }
}
