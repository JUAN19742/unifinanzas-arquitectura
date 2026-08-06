package com.unifinanzas.finance.repository

import com.unifinanzas.finance.entity.Contribution
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.math.BigDecimal

interface ContributionRepository : JpaRepository<Contribution, Long> {
    fun findByGoalIdOrderByContributedAtDesc(goalId: Long): List<Contribution>

    /** How much of a transaction's amount is already committed to goals — used to enforce that a transaction can't fund more than it's actually worth. */
    @Query("SELECT COALESCE(SUM(c.amount), 0) FROM Contribution c WHERE c.transaction.id = :transactionId")
    fun sumAmountByTransactionId(@Param("transactionId") transactionId: Long): BigDecimal
}
