package com.unifinanzas.users.service

import com.unifinanzas.users.dto.UserResponse
import com.unifinanzas.users.entity.User
import com.unifinanzas.users.exception.UserNotFoundException
import com.unifinanzas.users.mapper.toResponse
import com.unifinanzas.users.repository.UserRepository
import com.unifinanzas.users.security.CognitoAdminService
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class UserService(
    private val userRepository: UserRepository,
    private val cognitoAdminService: CognitoAdminService
) {
    private val log = LoggerFactory.getLogger(UserService::class.java)

    /**
     * Just-In-Time provisioning, keyed by "sub" (never by email — the
     * access_token this service authorizes with doesn't reliably carry one).
     */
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

    fun updateStatus(id: Long, active: Boolean): UserResponse {
        val user = userRepository.findById(id).orElseThrow { UserNotFoundException() }
        user.active = active
        val saved = userRepository.save(user)
        cognitoAdminService.setAccountEnabled(user.cognitoSub, active)
        log.info("User sub=[{}] status updated to active={}", user.cognitoSub, active)
        return saved.toResponse()
    }
}
