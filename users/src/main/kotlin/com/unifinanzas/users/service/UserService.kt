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
        val created = userRepository.save(User(cognitoSub = cognitoSub, email = email, name = name))
        log.info("event=user.provisioned | msg=New local profile created | userId=${created.id}")
        return created.toResponse()
    }

    fun listAll(): List<UserResponse> = userRepository.findAll().map { it.toResponse() }

    /** Audit trail: who (sub, via MDC), what changed (old -> new), when (timestamp, via the log line itself). */
    fun updateStatus(id: Long, active: Boolean): UserResponse {
        val user = userRepository.findById(id).orElseThrow { UserNotFoundException() }
        val previousStatus = user.active
        user.active = active
        val saved = userRepository.save(user)
        cognitoAdminService.setAccountEnabled(user.cognitoSub, active)
        log.info(
            "event=user.status.updated | msg=Account status changed | userId=${id} targetUserSub=${user.cognitoSub} previousActive=${previousStatus} newActive=${active}"
        )
        return saved.toResponse()
    }
}
