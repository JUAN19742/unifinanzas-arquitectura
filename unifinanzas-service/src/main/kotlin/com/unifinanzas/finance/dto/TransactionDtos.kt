package com.unifinanzas.finance.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.PastOrPresent
import jakarta.validation.constraints.Positive
import java.math.BigDecimal
import java.time.LocalDate

data class TransactionRequest(
    @field:NotBlank(message = "category is required")
    val category: String,

    @field:Pattern(regexp = "INCOME|EXPENSE", message = "type must be INCOME or EXPENSE")
    val type: String,

    @field:NotNull(message = "amount is required")
    @field:Positive(message = "amount must be greater than zero")
    val amount: BigDecimal,

    @field:NotNull(message = "date is required")
    @field:PastOrPresent(message = "a transaction date cannot be in the future")
    val date: LocalDate,

    val description: String? = null
)

data class TransactionResponse(
    val id: Long,
    val category: String,
    val type: String,
    val amount: BigDecimal,
    val date: LocalDate,
    val description: String?
)
