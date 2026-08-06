package com.unifinanzas.finance.mapper

import com.unifinanzas.finance.entity.Contribution
import com.unifinanzas.finance.entity.Goal
import com.unifinanzas.finance.entity.Transaction
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

class MapperTest {

    @Test
    fun `Transaction toResponse maps every field`() {
        val transaction = Transaction(
            id = 5L, ownerSub = "sub-1", category = "Food", type = "EXPENSE",
            amount = BigDecimal("12.50"), date = LocalDate.of(2026, 7, 20), description = "Lunch"
        )

        val response = transaction.toResponse()

        assertEquals(5L, response.id)
        assertEquals("Food", response.category)
        assertEquals("EXPENSE", response.type)
        assertEquals(0, response.amount.compareTo(BigDecimal("12.50")))
        assertEquals(LocalDate.of(2026, 7, 20), response.date)
        assertEquals("Lunch", response.description)
    }

    @Test
    fun `Goal toResponse maps every field including progress`() {
        val goal = Goal(
            id = 3L, ownerSub = "sub-1", name = "Course", goalType = "ACADEMIC",
            targetAmount = BigDecimal("200.00"), currentAmount = BigDecimal("50.00"),
            targetDate = LocalDate.of(2026, 12, 1), status = "ACTIVE"
        )

        val response = goal.toResponse()

        assertEquals(3L, response.id)
        assertEquals("ACADEMIC", response.goalType)
        assertEquals(0, response.targetAmount.compareTo(BigDecimal("200.00")))
        assertEquals(0, response.currentAmount.compareTo(BigDecimal("50.00")))
        assertEquals(0, response.remainingAmount.compareTo(BigDecimal("150.00")))
        assertEquals("ACTIVE", response.status)
    }

    @Test
    fun `Contribution toResponse maps every field including the parent goal id and the linked transaction id`() {
        val goal = Goal(id = 7L, ownerSub = "sub-1", name = "Course", goalType = "ACADEMIC", targetAmount = BigDecimal("100.00"), targetDate = LocalDate.now().plusMonths(1))
        val transaction = Transaction(id = 42L, ownerSub = "sub-1", category = "Savings", type = "EXPENSE", amount = BigDecimal("25.00"), date = LocalDate.now())
        val contributedAt = LocalDateTime.of(2026, 7, 24, 10, 0)
        val contribution = Contribution(id = 9L, goal = goal, transaction = transaction, amount = BigDecimal("25.00"), contributedAt = contributedAt)

        val response = contribution.toResponse()

        assertEquals(9L, response.id)
        assertEquals(7L, response.goalId)
        assertEquals(42L, response.transactionId)
        assertEquals(0, response.amount.compareTo(BigDecimal("25.00")))
        assertEquals(contributedAt, response.contributedAt)
    }
}
