package com.unifinanzas.finance.exception

/** The requested contribution would push currentAmount past targetAmount — a goal can never be "overfunded". Maps to 400. */
class ContributionExceedsGoalTargetException(message: String) : RuntimeException(message)
