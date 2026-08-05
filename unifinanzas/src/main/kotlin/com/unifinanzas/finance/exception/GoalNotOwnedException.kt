package com.unifinanzas.finance.exception

/** The authenticated user (by "sub") tried to touch someone else's goal. Maps to 403. */
class GoalNotOwnedException(message: String = "This goal doesn't belong to you") : RuntimeException(message)
