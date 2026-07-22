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
@Table(name = "goals")
class Goal(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(name = "owner_sub", nullable = false)
    var ownerSub: String,

    @Column(nullable = false)
    var name: String,

    /** ACADEMIC, PERSONAL, WORK, FINANCIAL or SOCIAL */
    @Column(name = "goal_type", nullable = false)
    var goalType: String,

    @Column(name = "target_amount", nullable = false)
    var targetAmount: BigDecimal,

    @Column(name = "current_amount", nullable = false)
    var currentAmount: BigDecimal = BigDecimal.ZERO,

    @Column(name = "target_date", nullable = false)
    var targetDate: LocalDate,

    /** ACTIVE or COMPLETED */
    @Column(nullable = false)
    var status: String = "ACTIVE",

    /** Logical delete: same pattern as Transaction. */
    @Column(nullable = false)
    var deleted: Boolean = false
)
