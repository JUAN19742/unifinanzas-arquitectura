package com.unifinanzas.users.dto

import java.time.LocalDateTime

data class UserResponse(
    val id: Long,
    val cognitoSub: String,
    val email: String?,
    val name: String,
    val createdAt: LocalDateTime,
    val active: Boolean
)

data class UpdateStatusRequest(
    val active: Boolean
)
