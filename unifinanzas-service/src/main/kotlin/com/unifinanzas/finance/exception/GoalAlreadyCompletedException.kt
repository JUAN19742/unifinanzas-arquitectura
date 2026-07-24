package com.unifinanzas.finance.exception

/** Business rule: no more contributions once a goal already reached its target. Maps to 400. */
class GoalAlreadyCompletedException(message: String = "This goal is already completed, no more contributions can be added") : RuntimeException(message)
