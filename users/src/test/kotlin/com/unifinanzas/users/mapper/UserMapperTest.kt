package com.unifinanzas.users.mapper

import com.unifinanzas.users.entity.User
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.LocalDateTime

class UserMapperTest {

    @Test
    fun `toResponse maps every field, including a null email`() {
        val createdAt = LocalDateTime.of(2026, 7, 15, 9, 0)
        val user = User(
            id = 5L, cognitoSub = "sub-5", email = null, name = "sub-5",
            createdAt = createdAt, active = true
        )

        val response = user.toResponse()

        assertEquals(5L, response.id)
        assertEquals("sub-5", response.cognitoSub)
        assertEquals(null, response.email)
        assertEquals("sub-5", response.name)
        assertEquals(createdAt, response.createdAt)
        assertEquals(true, response.active)
    }

    @Test
    fun `toResponse maps a populated email correctly`() {
        val user = User(id = 6L, cognitoSub = "sub-6", email = "estudiante@unifinanzas.com", name = "Estudiante")

        val response = user.toResponse()

        assertEquals("estudiante@unifinanzas.com", response.email)
    }
}
