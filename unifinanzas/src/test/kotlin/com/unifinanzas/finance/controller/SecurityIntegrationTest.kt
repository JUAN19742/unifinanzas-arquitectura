package com.unifinanzas.finance.controller

import com.unifinanzas.finance.config.TestJwtDecoderConfig
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

/** Exercises the REAL Spring Security filter chain — same purpose as in users. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestJwtDecoderConfig::class)
class SecurityIntegrationTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Test
    fun `finance endpoints without any token are rejected with 401`() {
        mockMvc.perform(get("/finance/transactions"))
            .andExpect(status().isUnauthorized)
    }

    @Test
    fun `finance endpoints accept any authenticated user, no specific role required`() {
        mockMvc.perform(
            get("/finance/transactions").with(jwt().jwt { it.claim("sub", "sub-1") })
        ).andExpect(status().isOk)
    }

    @Test
    fun `goals endpoint without any token is rejected with 401`() {
        mockMvc.perform(get("/finance/goals"))
            .andExpect(status().isUnauthorized)
    }
}
