package com.unifinanzas.finance.service

import com.unifinanzas.finance.dto.GoalRequest
import com.unifinanzas.finance.dto.GoalResponse
import com.unifinanzas.finance.entity.Goal
import com.unifinanzas.finance.mapper.toResponse
import com.unifinanzas.finance.repository.GoalRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class GoalService(private val goalRepository: GoalRepository) {

    private val log = LoggerFactory.getLogger(GoalService::class.java)

    fun listForOwner(ownerSub: String): List<GoalResponse> =
        goalRepository.findByOwnerSubAndDeletedFalse(ownerSub).map { it.toResponse() }

    fun create(ownerSub: String, request: GoalRequest): GoalResponse {
        val goal = Goal(
            ownerSub = ownerSub,
            name = request.name,
            goalType = request.goalType,
            targetAmount = request.targetAmount,
            targetDate = request.targetDate
        )
        val saved = goalRepository.save(goal)
        log.info("Goal [{}] created for owner=[{}]", saved.id, ownerSub)
        return saved.toResponse()
    }
}
