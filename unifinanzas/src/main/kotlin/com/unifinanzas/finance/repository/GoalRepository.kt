package com.unifinanzas.finance.repository

import com.unifinanzas.finance.entity.Goal
import org.springframework.data.jpa.repository.JpaRepository

interface GoalRepository : JpaRepository<Goal, Long> {
    /** Never returns logically-deleted rows. */
    fun findByOwnerSubAndDeletedFalse(ownerSub: String): List<Goal>
}
