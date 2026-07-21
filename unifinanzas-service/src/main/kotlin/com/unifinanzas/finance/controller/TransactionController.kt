package com.unifinanzas.finance.controller

import com.unifinanzas.finance.dto.TransactionRequest
import com.unifinanzas.finance.dto.TransactionResponse
import com.unifinanzas.finance.service.TransactionService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/finance/transactions")
class TransactionController(private val transactionService: TransactionService) {

    @GetMapping
    fun list(@AuthenticationPrincipal jwt: Jwt): List<TransactionResponse> =
        transactionService.listForOwner(jwt.subject)

    @PostMapping
    fun create(@AuthenticationPrincipal jwt: Jwt, @Valid @RequestBody request: TransactionRequest): ResponseEntity<TransactionResponse> =
        ResponseEntity.status(201).body(transactionService.create(jwt.subject, request))

    @PutMapping("/{id}")
    fun update(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: Long,
        @Valid @RequestBody request: TransactionRequest
    ): TransactionResponse = transactionService.update(jwt.subject, id, request)

    /** Logical delete: the row is kept, just marked as deleted. */
    @DeleteMapping("/{id}")
    fun delete(@AuthenticationPrincipal jwt: Jwt, @PathVariable id: Long): ResponseEntity<Void> {
        transactionService.softDelete(jwt.subject, id)
        return ResponseEntity.noContent().build()
    }
}
