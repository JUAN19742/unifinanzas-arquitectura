package com.unifinanzas.users.service

import com.unifinanzas.users.dto.UserResponse
import com.unifinanzas.users.entity.User
import com.unifinanzas.users.mapper.toResponse
import com.unifinanzas.users.repository.UserRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class UserService(private val userRepository: UserRepository) {

    private val log = LoggerFactory.getLogger(UserService::class.java)

    fun getOrCreateProfile(cognitoSub: String, email: String?, name: String): UserResponse {
        val existing = userRepository.findByCognitoSub(cognitoSub)
        if (existing.isPresent) {
            return existing.get().toResponse()
        }
        log.info("Provisioning new local profile for sub=[{}] (first authenticated request)", cognitoSub)
        val created = userRepository.save(User(cognitoSub = cognitoSub, email = email, name = name))
        return created.toResponse()
    }

    fun listAll(): List<UserResponse> = userRepository.findAll().map { it.toResponse() }
}
