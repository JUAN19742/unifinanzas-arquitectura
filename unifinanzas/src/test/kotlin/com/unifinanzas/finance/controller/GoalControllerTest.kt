package com.unifinanzas.finance.controller

import com.unifinanzas.finance.dto.ContributionRequest
import com.unifinanzas.finance.dto.GoalRequest
import com.unifinanzas.finance.dto.GoalResponse
import com.unifinanzas.finance.service.GoalService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.security.oauth2.jwt.Jwt
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

class GoalControllerTest {

    private val goalService: GoalService = mock()
    private val controller = GoalController(goalService)

    private fun jwt(sub: String) = Jwt.withTokenValue("token")
        .header("alg", "none")
        .claim("sub", sub)
        .issuedAt(Instant.now())
        .expiresAt(Instant.now().plusSeconds(60))
        .build()

    @Test
    fun `create returns 201 with the created goal`() {
        val request = GoalRequest("Course", "ACADEMIC", BigDecimal("100.00"), LocalDate.now().plusMonths(1))
        val response = GoalResponse(1L, "Course", "ACADEMIC", BigDecimal("100.00"), BigDecimal.ZERO, BigDecimal("100.00"), LocalDate.now().plusMonths(1), "ACTIVE")
        whenever(goalService.create("sub-1", request)).thenReturn(response)

        val result = controller.create(jwt("sub-1"), request)

        assertEquals(201, result.statusCode.value())
        assertEquals(response, result.body)
    }

    @Test
    fun `contribute delegates to the service with the id and the amount`() {
        val response = GoalResponse(1L, "Course", "ACADEMIC", BigDecimal("100.00"), BigDecimal("30.00"), BigDecimal("70.00"), LocalDate.now().plusMonths(1), "ACTIVE")
        whenever(goalService.contribute("sub-1", 1L, ContributionRequest(5L, BigDecimal("30.00")))).thenReturn(response)

        val result = controller.contribute(jwt("sub-1"), 1L, ContributionRequest(5L, BigDecimal("30.00")))

        assertEquals(response, result)
    }

    @Test
    fun `listContributions delegates to the service`() {
        whenever(goalService.listContributions("sub-1", 1L)).thenReturn(emptyList())

        val result = controller.listContributions(jwt("sub-1"), 1L)

        assertEquals(0, result.size)
    }

    @Test
    fun `delete returns 204 and calls softDelete`() {
        val result = controller.delete(jwt("sub-1"), 1L)

        assertEquals(204, result.statusCode.value())
        verify(goalService).softDelete("sub-1", 1L)
    }
}
