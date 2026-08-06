package com.unifinanzas.finance.exception

/** Only INCOME transactions can fund a goal contribution — an EXPENSE can't be "saved". Maps to 400. */
class TransactionNotIncomeException(message: String = "Only an INCOME transaction can fund a goal contribution") : RuntimeException(message)
