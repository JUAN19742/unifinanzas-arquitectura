package com.unifinanzas.finance.mapper

import com.unifinanzas.finance.dto.GoalResponse
import com.unifinanzas.finance.entity.Goal

fun Goal.toResponse(): GoalResponse = GoalResponse(
    id = this.id!!,
    name = this.name,
    goalType = this.goalType,
    targetAmount = this.targetAmount,
    currentAmount = this.currentAmount,
    targetDate = this.targetDate,
    status = this.status
)
