package com.unifinanzas.users.repository

import com.unifinanzas.users.entity.User
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional

interface UserRepository : JpaRepository<User, Long> {
    fun findByCognitoSub(cognitoSub: String): Optional<User>
}
