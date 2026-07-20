package com.unifinanzas.finance.repository

import com.unifinanzas.finance.entity.Transaction
import org.springframework.data.jpa.repository.JpaRepository

interface TransactionRepository : JpaRepository<Transaction, Long> {
    fun findByOwnerSub(ownerSub: String): List<Transaction>
}
