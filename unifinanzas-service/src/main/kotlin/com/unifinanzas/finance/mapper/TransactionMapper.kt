package com.unifinanzas.finance.mapper

import com.unifinanzas.finance.dto.TransactionResponse
import com.unifinanzas.finance.entity.Transaction

fun Transaction.toResponse(): TransactionResponse = TransactionResponse(
    id = this.id!!,
    category = this.category,
    type = this.type,
    amount = this.amount,
    date = this.date,
    description = this.description
)
