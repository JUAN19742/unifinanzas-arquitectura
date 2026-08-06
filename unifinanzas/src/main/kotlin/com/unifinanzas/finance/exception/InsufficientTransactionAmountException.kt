package com.unifinanzas.finance.exception

/** The transaction doesn't have enough of its amount left unallocated to cover this contribution. Maps to 400. */
class InsufficientTransactionAmountException(message: String) : RuntimeException(message)
