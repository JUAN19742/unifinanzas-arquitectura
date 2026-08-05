package com.unifinanzas.finance.repository

import com.unifinanzas.finance.entity.Contribution
import org.springframework.data.jpa.repository.JpaRepository

interface ContributionRepository : JpaRepository<Contribution, Long> {
    fun findByGoalIdOrderByContributedAtDesc(goalId: Long): List<Contribution>
}
