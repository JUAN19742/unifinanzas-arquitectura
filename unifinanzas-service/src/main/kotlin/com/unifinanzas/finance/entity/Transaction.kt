package com.unifinanzas.finance.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.LocalDate

@Entity
@Table(name = "transactions")
class Transaction(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(name = "owner_sub", nullable = false)
    var ownerSub: String,

    @Column(nullable = false)
    var category: String,

    @Column(nullable = false)
    var type: String,

    @Column(nullable = false)
    var amount: BigDecimal,

    @Column(nullable = false)
    var date: LocalDate,

    var description: String? = null
)
