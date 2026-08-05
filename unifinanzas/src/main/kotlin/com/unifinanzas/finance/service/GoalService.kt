package com.unifinanzas.finance.service

import com.unifinanzas.finance.dto.ContributionRequest
import com.unifinanzas.finance.dto.ContributionResponse
import com.unifinanzas.finance.dto.GoalRequest
import com.unifinanzas.finance.dto.GoalResponse
import com.unifinanzas.finance.entity.Contribution
import com.unifinanzas.finance.entity.Goal
import com.unifinanzas.finance.exception.GoalAlreadyCompletedException
import com.unifinanzas.finance.exception.GoalNotFoundException
import com.unifinanzas.finance.exception.GoalNotOwnedException
import com.unifinanzas.finance.mapper.toResponse
import com.unifinanzas.finance.repository.ContributionRepository
import com.unifinanzas.finance.repository.GoalRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class GoalService(
    private val goalRepository: GoalRepository,
    private val contributionRepository: ContributionRepository
) {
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
        log.info("event=goal.created | msg=Goal created | goalId=${saved.id} goalType=${saved.goalType} targetAmount=${saved.targetAmount}")
        return saved.toResponse()
    }

    /** Audit trail: what changed (old -> new values). */
    fun update(ownerSub: String, id: Long, request: GoalRequest): GoalResponse {
        val goal = getOwnedOrThrow(ownerSub, id)
        val previousTargetAmount = goal.targetAmount
        goal.name = request.name
        goal.goalType = request.goalType
        goal.targetAmount = request.targetAmount
        goal.targetDate = request.targetDate
        val saved = goalRepository.save(goal)
        log.info(
            "event=goal.updated | msg=Goal updated | goalId=${id} previousTargetAmount=${previousTargetAmount} newTargetAmount=${saved.targetAmount}"
        )
        return saved.toResponse()
    }

    /** Updates the running total AND keeps a permanent record of this specific contribution. */
    fun contribute(ownerSub: String, id: Long, request: ContributionRequest): GoalResponse {
        val goal = getOwnedOrThrow(ownerSub, id)
        if (goal.status == "COMPLETED") {
            log.warn("event=goal.contribution.rejected | msg=Goal already completed | goalId=${id} attemptedAmount=${request.amount}")
            throw GoalAlreadyCompletedException()
        }

        val savedContribution = contributionRepository.save(Contribution(goal = goal, amount = request.amount))
        log.info("event=contribution.recorded | msg=Contribution recorded | goalId=${id} contributionId=${savedContribution.id} amount=${request.amount}")

        goal.currentAmount = goal.currentAmount.add(request.amount)
        if (goal.currentAmount >= goal.targetAmount) {
            goal.status = "COMPLETED"
            log.info("event=goal.completed | msg=Goal reached its target | goalId=${id} finalAmount=${goal.currentAmount}")
        }
        val saved = goalRepository.save(goal)
        return saved.toResponse()
    }

    fun listContributions(ownerSub: String, goalId: Long): List<ContributionResponse> {
        getOwnedOrThrow(ownerSub, goalId) // just to enforce ownership before exposing history
        return contributionRepository.findByGoalIdOrderByContributedAtDesc(goalId).map { it.toResponse() }
    }

    /** Logical delete: flips the flag, the row stays in the database. */
    fun softDelete(ownerSub: String, id: Long) {
        val goal = getOwnedOrThrow(ownerSub, id)
        goal.deleted = true
        goalRepository.save(goal)
        log.info("event=goal.deleted | msg=Goal logically deleted | goalId=${id}")
    }

    private fun getOwnedOrThrow(ownerSub: String, id: Long): Goal {
        val goal = goalRepository.findById(id)
            .filter { !it.deleted }
            .orElseThrow { GoalNotFoundException() }
        if (goal.ownerSub != ownerSub) {
            throw GoalNotOwnedException()
        }
        return goal
    }
}
