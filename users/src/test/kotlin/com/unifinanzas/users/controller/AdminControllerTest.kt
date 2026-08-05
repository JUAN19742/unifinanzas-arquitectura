package com.unifinanzas.users.controller

import com.unifinanzas.users.dto.UpdateStatusRequest
import com.unifinanzas.users.dto.UserResponse
import com.unifinanzas.users.service.UserService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.time.LocalDateTime

class AdminControllerTest {

    private val userService: UserService = mock()
    private val controller = AdminController(userService)

    @Test
    fun `listUsers delegates straight to the service`() {
        val users = listOf(
            UserResponse(1L, "sub-1", "a@b.com", "Ana", LocalDateTime.now(), true),
            UserResponse(2L, "sub-2", null, "sub-2", LocalDateTime.now(), false)
        )
        whenever(userService.listAll()).thenReturn(users)

        val result = controller.listUsers()

        assertEquals(2, result.size)
    }

    @Test
    fun `updateStatus passes the id and the requested status through to the service`() {
        val response = UserResponse(1L, "sub-1", "a@b.com", "Ana", LocalDateTime.now(), false)
        whenever(userService.updateStatus(1L, false)).thenReturn(response)

        val result = controller.updateStatus(1L, UpdateStatusRequest(active = false))

        assertEquals(false, result.active)
    }
}
