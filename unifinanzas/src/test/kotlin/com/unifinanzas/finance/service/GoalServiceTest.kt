package com.unifinanzas.finance.service

import com.unifinanzas.finance.dto.ContributionRequest
import com.unifinanzas.finance.dto.GoalRequest
import com.unifinanzas.finance.entity.Contribution
import com.unifinanzas.finance.entity.Goal
import com.unifinanzas.finance.entity.Transaction
import com.unifinanzas.finance.exception.ContributionExceedsGoalTargetException
import com.unifinanzas.finance.exception.GoalAlreadyCompletedException
import com.unifinanzas.finance.exception.GoalNotFoundException
import com.unifinanzas.finance.exception.GoalNotOwnedException
import com.unifinanzas.finance.exception.InsufficientTransactionAmountException
import com.unifinanzas.finance.exception.TransactionNotFoundException
import com.unifinanzas.finance.exception.TransactionNotIncomeException
import com.unifinanzas.finance.exception.TransactionNotOwnedException
import com.unifinanzas.finance.repository.ContributionRepository
import com.unifinanzas.finance.repository.GoalRepository
import com.unifinanzas.finance.repository.TransactionRepository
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
    private val transactionRepository: TransactionRepository = mock()
    private val goalService = GoalService(goalRepository, contributionRepository, transactionRepository)

    private val duenio = "sub-owner"
    private val otroUsuario = "sub-other"

    private fun activeGoal(current: BigDecimal = BigDecimal("30.00"), target: BigDecimal = BigDecimal("100.00")) =
        Goal(id = 1L, ownerSub = duenio, name = "Course", goalType = "ACADEMIC", targetAmount = target, currentAmount = current, targetDate = LocalDate.now().plusMonths(1))

    private fun income(id: Long = 5L, owner: String = duenio, amount: BigDecimal = BigDecimal("200.00")) =
        Transaction(id = id, ownerSub = owner, category = "Salary", type = "INCOME", amount = amount, date = LocalDate.now())

    @Test
    fun `create starts the goal at zero and ACTIVE`() {
        val request = GoalRequest("Course", "ACADEMIC", BigDecimal("100.00"), LocalDate.now().plusMonths(1))
        whenever(goalRepository.save(any())).thenAnswer { it.getArgument<Goal>(0).apply { id = 1L } }

        val result = goalService.create(duenio, request)

        assertEquals(0, result.currentAmount.compareTo(BigDecimal.ZERO))
        assertEquals("ACTIVE", result.status)
    }

    @Test
    fun `contribute earmarks part of an existing INCOME transaction, it does not create a new one`() {
        val goal = activeGoal()
        val transaction = income()
        whenever(goalRepository.findById(1L)).thenReturn(Optional.of(goal))
        whenever(goalRepository.save(any())).thenAnswer { it.getArgument<Goal>(0) }
        whenever(transactionRepository.findById(5L)).thenReturn(Optional.of(transaction))
        whenever(contributionRepository.sumAmountByTransactionId(5L)).thenReturn(BigDecimal.ZERO)
        whenever(contributionRepository.save(any())).thenAnswer { it.getArgument<Contribution>(0).apply { id = 1L } }

        val result = goalService.contribute(duenio, 1L, ContributionRequest(5L, BigDecimal("20.00")))

        assertEquals(0, result.currentAmount.compareTo(BigDecimal("50.00")))
        assertEquals("ACTIVE", result.status)
    }

    @Test
    fun `contribute marks the goal COMPLETED once the target is reached`() {
        val goal = activeGoal(current = BigDecimal("90.00"))
        val transaction = income()
        whenever(goalRepository.findById(1L)).thenReturn(Optional.of(goal))
        whenever(goalRepository.save(any())).thenAnswer { it.getArgument<Goal>(0) }
        whenever(transactionRepository.findById(5L)).thenReturn(Optional.of(transaction))
        whenever(contributionRepository.sumAmountByTransactionId(5L)).thenReturn(BigDecimal.ZERO)
        whenever(contributionRepository.save(any())).thenAnswer { it.getArgument<Contribution>(0).apply { id = 2L } }

        val result = goalService.contribute(duenio, 1L, ContributionRequest(5L, BigDecimal("10.00")))

        assertEquals("COMPLETED", result.status)
    }

    @Test
    fun `contribute throws GoalAlreadyCompletedException before even looking at the transaction`() {
        val goal = activeGoal(current = BigDecimal("100.00"))
        goal.status = "COMPLETED"
        whenever(goalRepository.findById(1L)).thenReturn(Optional.of(goal))

        assertThrows(GoalAlreadyCompletedException::class.java) {
            goalService.contribute(duenio, 1L, ContributionRequest(5L, BigDecimal("5.00")))
        }
    }

    @Test
    fun `contribute throws TransactionNotFoundException when the transactionId does not exist`() {
        whenever(goalRepository.findById(1L)).thenReturn(Optional.of(activeGoal()))
        whenever(transactionRepository.findById(999L)).thenReturn(Optional.empty())

        assertThrows(TransactionNotFoundException::class.java) {
            goalService.contribute(duenio, 1L, ContributionRequest(999L, BigDecimal("10.00")))
        }
    }

    @Test
    fun `contribute throws TransactionNotOwnedException when the transaction belongs to someone else`() {
        whenever(goalRepository.findById(1L)).thenReturn(Optional.of(activeGoal()))
        whenever(transactionRepository.findById(5L)).thenReturn(Optional.of(income(owner = otroUsuario)))

        assertThrows(TransactionNotOwnedException::class.java) {
            goalService.contribute(duenio, 1L, ContributionRequest(5L, BigDecimal("10.00")))
        }
    }

    @Test
    fun `contribute throws TransactionNotIncomeException when the source transaction is an EXPENSE`() {
        val expense = Transaction(id = 6L, ownerSub = duenio, category = "Food", type = "EXPENSE", amount = BigDecimal("50.00"), date = LocalDate.now())
        whenever(goalRepository.findById(1L)).thenReturn(Optional.of(activeGoal()))
        whenever(transactionRepository.findById(6L)).thenReturn(Optional.of(expense))

        assertThrows(TransactionNotIncomeException::class.java) {
            goalService.contribute(duenio, 1L, ContributionRequest(6L, BigDecimal("10.00")))
        }
    }

    @Test
    fun `contribute throws InsufficientTransactionAmountException when the requested amount exceeds what's left`() {
        val transaction = income(amount = BigDecimal("100.00"))
        whenever(goalRepository.findById(1L)).thenReturn(Optional.of(activeGoal()))
        whenever(transactionRepository.findById(5L)).thenReturn(Optional.of(transaction))
        // 80 of the 100 was already committed elsewhere — only 20 left.
        whenever(contributionRepository.sumAmountByTransactionId(5L)).thenReturn(BigDecimal("80.00"))

        assertThrows(InsufficientTransactionAmountException::class.java) {
            goalService.contribute(duenio, 1L, ContributionRequest(5L, BigDecimal("21.00")))
        }
    }

    @Test
    fun `contribute succeeds when the requested amount exactly matches what's left`() {
        val transaction = income(amount = BigDecimal("100.00"))
        whenever(goalRepository.findById(1L)).thenReturn(Optional.of(activeGoal()))
        whenever(goalRepository.save(any())).thenAnswer { it.getArgument<Goal>(0) }
        whenever(transactionRepository.findById(5L)).thenReturn(Optional.of(transaction))
        whenever(contributionRepository.sumAmountByTransactionId(5L)).thenReturn(BigDecimal("80.00"))
        whenever(contributionRepository.save(any())).thenAnswer { it.getArgument<Contribution>(0).apply { id = 3L } }

        val result = goalService.contribute(duenio, 1L, ContributionRequest(5L, BigDecimal("20.00")))

        assertEquals(0, result.currentAmount.compareTo(BigDecimal("50.00")))
    }

    @Test
    fun `contribute throws ContributionExceedsGoalTargetException when the amount would overshoot the target`() {
        // target 1000, current 200 -> only 800 is left, but we ask for 1000
        val goal = activeGoal(current = BigDecimal("200.00"), target = BigDecimal("1000.00"))
        val transaction = income(amount = BigDecimal("1000.00"))
        whenever(goalRepository.findById(1L)).thenReturn(Optional.of(goal))
        whenever(transactionRepository.findById(5L)).thenReturn(Optional.of(transaction))

        assertThrows(ContributionExceedsGoalTargetException::class.java) {
            goalService.contribute(duenio, 1L, ContributionRequest(5L, BigDecimal("1000.00")))
        }
    }

    @Test
    fun `contribute succeeds and completes the goal when the amount exactly matches what's left to the target`() {
        val goal = activeGoal(current = BigDecimal("200.00"), target = BigDecimal("1000.00"))
        val transaction = income(amount = BigDecimal("1000.00"))
        whenever(goalRepository.findById(1L)).thenReturn(Optional.of(goal))
        whenever(goalRepository.save(any())).thenAnswer { it.getArgument<Goal>(0) }
        whenever(transactionRepository.findById(5L)).thenReturn(Optional.of(transaction))
        whenever(contributionRepository.sumAmountByTransactionId(5L)).thenReturn(BigDecimal.ZERO)
        whenever(contributionRepository.save(any())).thenAnswer { it.getArgument<Contribution>(0).apply { id = 4L } }

        val result = goalService.contribute(duenio, 1L, ContributionRequest(5L, BigDecimal("800.00")))

        assertEquals(0, result.currentAmount.compareTo(BigDecimal("1000.00")))
        assertEquals(0, result.remainingAmount.compareTo(BigDecimal.ZERO))
        assertEquals("COMPLETED", result.status)
    }

    @Test
    fun `contribute throws GoalNotOwnedException for another user's goal, before even checking the transaction`() {
        val ajena = Goal(id = 2L, ownerSub = otroUsuario, name = "Trip", goalType = "PERSONAL", targetAmount = BigDecimal("300.00"), targetDate = LocalDate.now().plusMonths(2))
        whenever(goalRepository.findById(2L)).thenReturn(Optional.of(ajena))

        assertThrows(GoalNotOwnedException::class.java) {
            goalService.contribute(duenio, 2L, ContributionRequest(5L, BigDecimal("10.00")))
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
        val goal = activeGoal()
        val transaction = income()
        whenever(goalRepository.findById(1L)).thenReturn(Optional.of(goal))
        whenever(contributionRepository.findByGoalIdOrderByContributedAtDesc(1L)).thenReturn(
            listOf(Contribution(id = 1L, goal = goal, transaction = transaction, amount = BigDecimal("20.00")))
        )

        val result = goalService.listContributions(duenio, 1L)

        assertEquals(1, result.size)
        assertEquals(5L, result[0].transactionId)
    }

    @Test
    fun `softDelete flips the flag instead of removing the row`() {
        val goal = activeGoal()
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
