package com.unifinanzas.finance.service

import com.unifinanzas.finance.dto.TransactionRequest
import com.unifinanzas.finance.dto.TransactionResponse
import com.unifinanzas.finance.entity.Transaction
import com.unifinanzas.finance.exception.TransactionNotFoundException
import com.unifinanzas.finance.exception.TransactionNotOwnedException
import com.unifinanzas.finance.mapper.toResponse
import com.unifinanzas.finance.repository.TransactionRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class TransactionService(private val transactionRepository: TransactionRepository) {

    private val log = LoggerFactory.getLogger(TransactionService::class.java)

    fun listForOwner(ownerSub: String): List<TransactionResponse> =
        transactionRepository.findByOwnerSubAndDeletedFalse(ownerSub).map { it.toResponse() }

    fun create(ownerSub: String, request: TransactionRequest): TransactionResponse {
        val transaction = Transaction(
            ownerSub = ownerSub,
            category = request.category,
            type = request.type,
            amount = request.amount,
            date = request.date,
            description = request.description
        )
        val saved = transactionRepository.save(transaction)
        log.info("Transaction [{}] created for owner=[{}]", saved.id, ownerSub)
        return saved.toResponse()
    }

    fun update(ownerSub: String, id: Long, request: TransactionRequest): TransactionResponse {
        val transaction = getOwnedOrThrow(ownerSub, id)
        transaction.category = request.category
        transaction.type = request.type
        transaction.amount = request.amount
        transaction.date = request.date
        transaction.description = request.description
        val saved = transactionRepository.save(transaction)
        log.info("Transaction [{}] updated by owner=[{}]", id, ownerSub)
        return saved.toResponse()
    }

    /** Logical delete: flips the flag, the row stays in the database. */
    fun softDelete(ownerSub: String, id: Long) {
        val transaction = getOwnedOrThrow(ownerSub, id)
        transaction.deleted = true
        transactionRepository.save(transaction)
        log.info("Transaction [{}] logically deleted by owner=[{}]", id, ownerSub)
    }

    private fun getOwnedOrThrow(ownerSub: String, id: Long): Transaction {
        val transaction = transactionRepository.findById(id)
            .filter { !it.deleted }
            .orElseThrow { TransactionNotFoundException() }
        if (transaction.ownerSub != ownerSub) {
            throw TransactionNotOwnedException()
        }
        return transaction
    }
}
