package com.unifinanzas.finance.mapper

import com.unifinanzas.finance.dto.ContributionResponse
import com.unifinanzas.finance.entity.Contribution

fun Contribution.toResponse(): ContributionResponse = ContributionResponse(
    id = this.id!!,
    goalId = this.goal.id!!,
    transactionId = this.transaction.id!!,
    amount = this.amount,
    contributedAt = this.contributedAt
)
