package com.unifinanzas.finance.exception

/** The authenticated user (by "sub") tried to touch someone else's transaction. Maps to 403. */
class TransactionNotOwnedException(message: String = "This transaction doesn't belong to you") : RuntimeException(message)
