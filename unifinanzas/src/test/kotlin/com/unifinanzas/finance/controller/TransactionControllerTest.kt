package com.unifinanzas.finance.controller

import com.unifinanzas.finance.dto.TransactionRequest
import com.unifinanzas.finance.dto.TransactionResponse
import com.unifinanzas.finance.service.TransactionService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.security.oauth2.jwt.Jwt
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

class TransactionControllerTest {

    private val transactionService: TransactionService = mock()
    private val controller = TransactionController(transactionService)

    private fun jwt(sub: String) = Jwt.withTokenValue("token")
        .header("alg", "none")
        .claim("sub", sub)
        .issuedAt(Instant.now())
        .expiresAt(Instant.now().plusSeconds(60))
        .build()

    @Test
    fun `list delegates to the service using the sub from the token`() {
        whenever(transactionService.listForOwner("sub-1")).thenReturn(emptyList())

        val result = controller.list(jwt("sub-1"))

        assertEquals(0, result.size)
        verify(transactionService).listForOwner("sub-1")
    }

    @Test
    fun `create returns 201 with the created transaction`() {
        val request = TransactionRequest("Food", "EXPENSE", BigDecimal("8.50"), LocalDate.now(), null)
        val response = TransactionResponse(1L, "Food", "EXPENSE", BigDecimal("8.50"), LocalDate.now(), null)
        whenever(transactionService.create("sub-1", request)).thenReturn(response)

        val result = controller.create(jwt("sub-1"), request)

        assertEquals(201, result.statusCode.value())
        assertEquals(response, result.body)
    }

    @Test
    fun `delete returns 204 with no body`() {
        val result = controller.delete(jwt("sub-1"), 1L)

        assertEquals(204, result.statusCode.value())
        verify(transactionService).softDelete("sub-1", 1L)
    }
}
