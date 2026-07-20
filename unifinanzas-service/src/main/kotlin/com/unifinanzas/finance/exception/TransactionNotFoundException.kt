package com.unifinanzas.finance.exception

/** Maps to 404. */
class TransactionNotFoundException(message: String = "Transaction not found") : RuntimeException(message)
