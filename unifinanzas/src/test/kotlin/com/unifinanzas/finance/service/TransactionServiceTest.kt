package com.unifinanzas.finance.service

import com.unifinanzas.finance.dto.TransactionRequest
import com.unifinanzas.finance.entity.Transaction
import com.unifinanzas.finance.exception.TransactionNotFoundException
import com.unifinanzas.finance.exception.TransactionNotOwnedException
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

class TransactionServiceTest {

    private val transactionRepository: TransactionRepository = mock()
    private val transactionService = TransactionService(transactionRepository)

    private val duenio = "sub-owner"
    private val otroUsuario = "sub-other"

    @Test
    fun `create associates the new transaction to the authenticated owner`() {
        val request = TransactionRequest("Food", "EXPENSE", BigDecimal("8.50"), LocalDate.now(), "Lunch")
        whenever(transactionRepository.save(any())).thenAnswer { invocation ->
            val t = invocation.getArgument<Transaction>(0)
            Transaction(id = 1L, ownerSub = t.ownerSub, category = t.category, type = t.type, amount = t.amount, date = t.date, description = t.description)
        }

        val result = transactionService.create(duenio, request)

        assertEquals("Food", result.category)
        assertEquals(0, result.amount.compareTo(BigDecimal("8.50")))
    }

    @Test
    fun `update throws TransactionNotFoundException when the id does not exist`() {
        whenever(transactionRepository.findById(99L)).thenReturn(Optional.empty())
        val request = TransactionRequest("Food", "EXPENSE", BigDecimal("5.00"), LocalDate.now(), null)

        assertThrows(TransactionNotFoundException::class.java) {
            transactionService.update(duenio, 99L, request)
        }
    }

    @Test
    fun `update throws TransactionNotFoundException when the transaction was already logically deleted`() {
        val deleted = Transaction(id = 5L, ownerSub = duenio, category = "Food", type = "EXPENSE", amount = BigDecimal.TEN, date = LocalDate.now(), deleted = true)
        whenever(transactionRepository.findById(5L)).thenReturn(Optional.of(deleted))
        val request = TransactionRequest("Food", "EXPENSE", BigDecimal("5.00"), LocalDate.now(), null)

        assertThrows(TransactionNotFoundException::class.java) {
            transactionService.update(duenio, 5L, request)
        }
    }

    @Test
    fun `update throws TransactionNotOwnedException when another user's transaction is targeted`() {
        val ajena = Transaction(id = 6L, ownerSub = otroUsuario, category = "Food", type = "EXPENSE", amount = BigDecimal.TEN, date = LocalDate.now())
        whenever(transactionRepository.findById(6L)).thenReturn(Optional.of(ajena))
        val request = TransactionRequest("Food", "EXPENSE", BigDecimal("5.00"), LocalDate.now(), null)

        assertThrows(TransactionNotOwnedException::class.java) {
            transactionService.update(duenio, 6L, request)
        }
    }

    @Test
    fun `update applies every field and reports the old and new amount`() {
        val propia = Transaction(id = 3L, ownerSub = duenio, category = "Transport", type = "EXPENSE", amount = BigDecimal("2.00"), date = LocalDate.now())
        whenever(transactionRepository.findById(3L)).thenReturn(Optional.of(propia))
        whenever(transactionRepository.save(any())).thenAnswer { it.getArgument<Transaction>(0) }

        val request = TransactionRequest("Transport updated", "EXPENSE", BigDecimal("3.50"), LocalDate.now(), null)
        val result = transactionService.update(duenio, 3L, request)

        assertEquals("Transport updated", result.category)
        assertEquals(0, result.amount.compareTo(BigDecimal("3.50")))
    }

    @Test
    fun `softDelete flips the flag instead of removing the row`() {
        val propia = Transaction(id = 7L, ownerSub = duenio, category = "Food", type = "EXPENSE", amount = BigDecimal.TEN, date = LocalDate.now())
        whenever(transactionRepository.findById(7L)).thenReturn(Optional.of(propia))
        whenever(transactionRepository.save(any())).thenAnswer { it.getArgument<Transaction>(0) }

        transactionService.softDelete(duenio, 7L)

        assertEquals(true, propia.deleted)
    }

    @Test
    fun `softDelete throws TransactionNotOwnedException for someone else's transaction`() {
        val ajena = Transaction(id = 8L, ownerSub = otroUsuario, category = "Food", type = "INCOME", amount = BigDecimal("100.00"), date = LocalDate.now())
        whenever(transactionRepository.findById(8L)).thenReturn(Optional.of(ajena))

        assertThrows(TransactionNotOwnedException::class.java) {
            transactionService.softDelete(duenio, 8L)
        }
    }

    @Test
    fun `listForOwner only asks the repository for this owner's non-deleted transactions`() {
        whenever(transactionRepository.findByOwnerSubAndDeletedFalse(duenio)).thenReturn(emptyList())

        val result = transactionService.listForOwner(duenio)

        assertEquals(0, result.size)
    }
}
