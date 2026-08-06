package com.unifinanzas.finance.mapper

import com.unifinanzas.finance.dto.GoalResponse
import com.unifinanzas.finance.entity.Goal
import java.math.BigDecimal

fun Goal.toResponse(): GoalResponse = GoalResponse(
    id = this.id!!,
    name = this.name,
    goalType = this.goalType,
    targetAmount = this.targetAmount,
    currentAmount = this.currentAmount,
    // .max(ZERO) is just a safety net — the service layer now prevents a
    // contribution from ever pushing currentAmount past targetAmount.
    remainingAmount = this.targetAmount.subtract(this.currentAmount).max(BigDecimal.ZERO),
    targetDate = this.targetDate,
    status = this.status
)
