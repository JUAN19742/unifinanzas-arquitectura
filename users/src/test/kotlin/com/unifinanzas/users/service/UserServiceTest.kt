package com.unifinanzas.users.service

import com.unifinanzas.users.entity.User
import com.unifinanzas.users.exception.UserNotFoundException
import com.unifinanzas.users.repository.UserRepository
import com.unifinanzas.users.security.CognitoAdminService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.util.Optional

class UserServiceTest {

    private val userRepository: UserRepository = mock()
    private val cognitoAdminService: CognitoAdminService = mock()
    private val userService = UserService(userRepository, cognitoAdminService)

    @Test
    fun `getOrCreateProfile returns the existing profile when the sub is already known`() {
        val existing = User(id = 1L, cognitoSub = "sub-1", email = "a@b.com", name = "Ana")
        whenever(userRepository.findByCognitoSub("sub-1")).thenReturn(Optional.of(existing))

        val result = userService.getOrCreateProfile("sub-1", "a@b.com", "Ana")

        assertEquals(1L, result.id)
        assertEquals("sub-1", result.cognitoSub)
        verify(userRepository, never()).save(any())
    }

    @Test
    fun `getOrCreateProfile creates a new profile on first contact (JIT provisioning)`() {
        whenever(userRepository.findByCognitoSub("sub-2")).thenReturn(Optional.empty())
        whenever(userRepository.save(any())).thenAnswer { it.getArgument<User>(0).apply { id = 10L } }

        val result = userService.getOrCreateProfile("sub-2", null, "sub-2")

        assertEquals(10L, result.id)
        assertEquals("sub-2", result.cognitoSub)
        assertEquals(null, result.email)
        assertTrue(result.active)
    }

    @Test
    fun `listAll maps every stored user`() {
        whenever(userRepository.findAll()).thenReturn(
            listOf(
                User(id = 1L, cognitoSub = "sub-1", email = "a@b.com", name = "Ana"),
                User(id = 2L, cognitoSub = "sub-2", email = null, name = "sub-2")
            )
        )

        val result = userService.listAll()

        assertEquals(2, result.size)
    }

    @Test
    fun `updateStatus throws UserNotFoundException when the id does not exist`() {
        whenever(userRepository.findById(99L)).thenReturn(Optional.empty())

        assertThrows(UserNotFoundException::class.java) {
            userService.updateStatus(99L, false)
        }
    }

    @Test
    fun `updateStatus updates locally and also calls Cognito to enable or disable the account`() {
        val user = User(id = 1L, cognitoSub = "sub-1", email = "a@b.com", name = "Ana", active = true)
        whenever(userRepository.findById(1L)).thenReturn(Optional.of(user))
        whenever(userRepository.save(any())).thenAnswer { it.getArgument<User>(0) }

        val result = userService.updateStatus(1L, false)

        assertEquals(false, result.active)
        verify(cognitoAdminService).setAccountEnabled("sub-1", false)
    }
}
