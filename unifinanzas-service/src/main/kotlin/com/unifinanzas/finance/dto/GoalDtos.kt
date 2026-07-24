package com.unifinanzas.finance.dto

import jakarta.validation.constraints.Future
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Positive
import java.math.BigDecimal
import java.time.LocalDate

data class GoalRequest(
    @field:NotBlank(message = "name is required")
    val name: String,

    @field:NotBlank(message = "goalType is required")
    @field:Pattern(
        regexp = "ACADEMIC|PERSONAL|WORK|FINANCIAL|SOCIAL",
        message = "goalType must be ACADEMIC, PERSONAL, WORK, FINANCIAL or SOCIAL"
    )
    val goalType: String,

    @field:NotNull(message = "targetAmount is required")
    @field:Positive(message = "targetAmount must be greater than zero")
    val targetAmount: BigDecimal,

    @field:NotNull(message = "targetDate is required")
    @field:Future(message = "targetDate must be a future date")
    val targetDate: LocalDate
)

data class ContributionRequest(
    @field:NotNull(message = "amount is required")
    @field:Positive(message = "amount must be greater than zero")
    val amount: BigDecimal
)

data class GoalResponse(
    val id: Long,
    val name: String,
    val goalType: String,
    val targetAmount: BigDecimal,
    val currentAmount: BigDecimal,
    val targetDate: LocalDate,
    val status: String
)
