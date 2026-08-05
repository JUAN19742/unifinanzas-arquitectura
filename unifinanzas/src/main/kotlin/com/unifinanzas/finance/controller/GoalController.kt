package com.unifinanzas.finance.controller

import com.unifinanzas.finance.dto.ContributionRequest
import com.unifinanzas.finance.dto.ContributionResponse
import com.unifinanzas.finance.dto.GoalRequest
import com.unifinanzas.finance.dto.GoalResponse
import com.unifinanzas.finance.service.GoalService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/finance/goals")
class GoalController(private val goalService: GoalService) {

    @GetMapping
    fun list(@AuthenticationPrincipal jwt: Jwt): List<GoalResponse> =
        goalService.listForOwner(jwt.subject)

    @PostMapping
    fun create(@AuthenticationPrincipal jwt: Jwt, @Valid @RequestBody request: GoalRequest): ResponseEntity<GoalResponse> =
        ResponseEntity.status(201).body(goalService.create(jwt.subject, request))

    @PatchMapping("/{id}/contribute")
    fun contribute(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: Long,
        @Valid @RequestBody request: ContributionRequest
    ): GoalResponse = goalService.contribute(jwt.subject, id, request)

    /** Full history of individual contributions made towards this goal. */
    @GetMapping("/{id}/contributions")
    fun listContributions(@AuthenticationPrincipal jwt: Jwt, @PathVariable id: Long): List<ContributionResponse> =
        goalService.listContributions(jwt.subject, id)

    @PutMapping("/{id}")
    fun update(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: Long,
        @Valid @RequestBody request: GoalRequest
    ): GoalResponse = goalService.update(jwt.subject, id, request)

    /** Logical delete: the row is kept, just marked as deleted. */
    @DeleteMapping("/{id}")
    fun delete(@AuthenticationPrincipal jwt: Jwt, @PathVariable id: Long): ResponseEntity<Void> {
        goalService.softDelete(jwt.subject, id)
        return ResponseEntity.noContent().build()
    }
}
