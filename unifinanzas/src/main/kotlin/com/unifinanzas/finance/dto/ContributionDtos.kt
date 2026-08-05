package com.unifinanzas.finance.dto

import java.math.BigDecimal
import java.time.LocalDateTime

data class ContributionResponse(
    val id: Long,
    val goalId: Long,
    val amount: BigDecimal,
    val contributedAt: LocalDateTime
)
