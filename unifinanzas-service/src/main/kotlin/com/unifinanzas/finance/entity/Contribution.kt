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
 * One row per contribution made towards a Goal — this is what gives goals a
 * real history instead of just a single "currentAmount" number that overwrites
 * itself. This is the third entity for this microservice's own database
 * (replacing the earlier Category entity).
 */
@Entity
@Table(name = "contributions")
class Contribution(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "goal_id", nullable = false)
    var goal: Goal,

    @Column(nullable = false)
    var amount: BigDecimal,

    @Column(name = "contributed_at", nullable = false)
    var contributedAt: LocalDateTime = LocalDateTime.now()
)
