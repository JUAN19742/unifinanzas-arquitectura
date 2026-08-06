package com.unifinanzas.finance.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.LocalDateTime

/**
 * A weak entity: a row only makes sense in the context of BOTH a Goal and a
 * Transaction — it doesn't stand on its own. It represents a slice of an
 * existing INCOME transaction being earmarked towards a savings goal (see
 * GoalService.contribute) — no money is created here, it's only allocated.
 * This is what connects all three tables of this database in the ERD,
 * entirely within this microservice's own data — no relationship ever
 * crosses into the users microservice.
 */
@Entity
@Table(name = "contributions")
class Contribution(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "goal_id", nullable = false)
    var goal: Goal,

    /** The INCOME transaction this contribution is funded from. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id", nullable = false)
    var transaction: Transaction,

    @Column(nullable = false)
    var amount: BigDecimal,

    @Column(name = "contributed_at", nullable = false)
    var contributedAt: LocalDateTime = LocalDateTime.now()
)
