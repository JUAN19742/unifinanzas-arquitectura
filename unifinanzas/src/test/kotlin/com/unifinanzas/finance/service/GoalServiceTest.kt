package com.unifinanzas.finance.service

import com.unifinanzas.finance.dto.ContributionRequest
import com.unifinanzas.finance.dto.GoalRequest
import com.unifinanzas.finance.entity.Contribution
import com.unifinanzas.finance.entity.Goal
import com.unifinanzas.finance.exception.GoalAlreadyCompletedException
import com.unifinanzas.finance.exception.GoalNotFoundException
import com.unifinanzas.finance.exception.GoalNotOwnedException
import com.unifinanzas.finance.repository.ContributionRepository
import com.unifinanzas.finance.repository.GoalRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.math.BigDecimal
import java.time.LocalDate
import java.util.Optional

class GoalServiceTest {

    private val goalRepository: GoalRepository = mock()
    private val contributionRepository: ContributionRepository = mock()
    private val goalService = GoalService(goalRepository, contributionRepository)

    private val duenio = "sub-owner"
    private val otroUsuario = "sub-other"

    @Test
    fun `create starts the goal at zero and ACTIVE`() {
        val request = GoalRequest("Course", "ACADEMIC", BigDecimal("100.00"), LocalDate.now().plusMonths(1))
        whenever(goalRepository.save(any())).thenAnswer { it.getArgument<Goal>(0).apply { id = 1L } }

        val result = goalService.create(duenio, request)

        assertEquals(0, result.currentAmount.compareTo(BigDecimal.ZERO))
        assertEquals("ACTIVE", result.status)
    }

    @Test
    fun `contribute adds the amount without completing the goal`() {
        val goal = Goal(id = 1L, ownerSub = duenio, name = "Course", goalType = "ACADEMIC", targetAmount = BigDecimal("100.00"), currentAmount = BigDecimal("30.00"), targetDate = LocalDate.now().plusMonths(1))
        whenever(goalRepository.findById(1L)).thenReturn(Optional.of(goal))
        whenever(goalRepository.save(any())).thenAnswer { it.getArgument<Goal>(0) }
        whenever(contributionRepository.save(any())).thenAnswer { it.getArgument<Contribution>(0).apply { id = 1L } }

        val result = goalService.contribute(duenio, 1L, ContributionRequest(BigDecimal("20.00")))

        assertEquals(0, result.currentAmount.compareTo(BigDecimal("50.00")))
        assertEquals("ACTIVE", result.status)
    }

    @Test
    fun `contribute marks the goal COMPLETED once the target is reached`() {
        val goal = Goal(id = 1L, ownerSub = duenio, name = "Course", goalType = "ACADEMIC", targetAmount = BigDecimal("100.00"), currentAmount = BigDecimal("90.00"), targetDate = LocalDate.now().plusMonths(1))
        whenever(goalRepository.findById(1L)).thenReturn(Optional.of(goal))
        whenever(goalRepository.save(any())).thenAnswer { it.getArgument<Goal>(0) }
        whenever(contributionRepository.save(any())).thenAnswer { it.getArgument<Contribution>(0).apply { id = 2L } }

        val result = goalService.contribute(duenio, 1L, ContributionRequest(BigDecimal("10.00")))

        assertEquals("COMPLETED", result.status)
    }

    @Test
    fun `contribute throws GoalAlreadyCompletedException when the goal is already COMPLETED`() {
        val goal = Goal(id = 1L, ownerSub = duenio, name = "Course", goalType = "ACADEMIC", targetAmount = BigDecimal("100.00"), currentAmount = BigDecimal("100.00"), targetDate = LocalDate.now().plusMonths(1), status = "COMPLETED")
        whenever(goalRepository.findById(1L)).thenReturn(Optional.of(goal))

        assertThrows(GoalAlreadyCompletedException::class.java) {
            goalService.contribute(duenio, 1L, ContributionRequest(BigDecimal("5.00")))
        }
    }

    @Test
    fun `contribute throws GoalNotOwnedException for another user's goal`() {
        val ajena = Goal(id = 2L, ownerSub = otroUsuario, name = "Trip", goalType = "PERSONAL", targetAmount = BigDecimal("300.00"), targetDate = LocalDate.now().plusMonths(2))
        whenever(goalRepository.findById(2L)).thenReturn(Optional.of(ajena))

        assertThrows(GoalNotOwnedException::class.java) {
            goalService.contribute(duenio, 2L, ContributionRequest(BigDecimal("10.00")))
        }
    }

    @Test
    fun `listContributions enforces ownership before returning the history`() {
        val ajena = Goal(id = 2L, ownerSub = otroUsuario, name = "Trip", goalType = "PERSONAL", targetAmount = BigDecimal("300.00"), targetDate = LocalDate.now().plusMonths(2))
        whenever(goalRepository.findById(2L)).thenReturn(Optional.of(ajena))

        assertThrows(GoalNotOwnedException::class.java) {
            goalService.listContributions(duenio, 2L)
        }
    }

    @Test
    fun `listContributions returns the recorded contributions when the goal belongs to the caller`() {
        val goal = Goal(id = 1L, ownerSub = duenio, name = "Course", goalType = "ACADEMIC", targetAmount = BigDecimal("100.00"), targetDate = LocalDate.now().plusMonths(1))
        whenever(goalRepository.findById(1L)).thenReturn(Optional.of(goal))
        whenever(contributionRepository.findByGoalIdOrderByContributedAtDesc(1L)).thenReturn(
            listOf(Contribution(id = 1L, goal = goal, amount = BigDecimal("20.00")))
        )

        val result = goalService.listContributions(duenio, 1L)

        assertEquals(1, result.size)
    }

    @Test
    fun `softDelete flips the flag instead of removing the row`() {
        val goal = Goal(id = 1L, ownerSub = duenio, name = "Course", goalType = "ACADEMIC", targetAmount = BigDecimal("100.00"), targetDate = LocalDate.now().plusMonths(1))
        whenever(goalRepository.findById(1L)).thenReturn(Optional.of(goal))
        whenever(goalRepository.save(any())).thenAnswer { it.getArgument<Goal>(0) }

        goalService.softDelete(duenio, 1L)

        assertEquals(true, goal.deleted)
    }

    @Test
    fun `getOwnedOrThrow (via update) throws GoalNotFoundException once the goal was logically deleted`() {
        val deleted = Goal(id = 1L, ownerSub = duenio, name = "Course", goalType = "ACADEMIC", targetAmount = BigDecimal("100.00"), targetDate = LocalDate.now().plusMonths(1), deleted = true)
        whenever(goalRepository.findById(1L)).thenReturn(Optional.of(deleted))

        assertThrows(GoalNotFoundException::class.java) {
            goalService.update(duenio, 1L, GoalRequest("Course", "ACADEMIC", BigDecimal("120.00"), LocalDate.now().plusMonths(1)))
        }
    }
}
