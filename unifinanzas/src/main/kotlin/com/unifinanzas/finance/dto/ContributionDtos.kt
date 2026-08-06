package com.unifinanzas.finance.dto

import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import java.math.BigDecimal
import java.time.LocalDateTime

data class ContributionRequest(
    @field:NotNull(message = "transactionId is required")
    val transactionId: Long,

    @field:NotNull(message = "amount is required")
    @field:Positive(message = "amount must be greater than zero")
    val amount: BigDecimal
)

data class ContributionResponse(
    val id: Long,
    val goalId: Long,
    val transactionId: Long,
    val amount: BigDecimal,
    val contributedAt: LocalDateTime
)
