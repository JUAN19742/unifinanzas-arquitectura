package com.unifinanzas.users.mapper

import com.unifinanzas.users.dto.UserResponse
import com.unifinanzas.users.entity.User

fun User.toResponse(): UserResponse = UserResponse(
    id = this.id!!,
    cognitoSub = this.cognitoSub,
    email = this.email,
    name = this.name,
    createdAt = this.createdAt,
    active = this.active
)
