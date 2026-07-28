package com.unifinanzas.users.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalDateTime

/**
 * Identified by Cognito's "sub" claim — a stable UUID present in EVERY token
 * type Cognito issues (access_token and id_token alike). Email is nullable
 * on purpose: this service authorizes requests using the access_token, which
 * does not carry the email claim by default (only id_token does). Who you
 * are is decided by "sub", never by email.
 */
@Entity
@Table(name = "users")
class User(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(name = "cognito_sub", nullable = false, unique = true)
    var cognitoSub: String,

    @Column(nullable = true)
    var email: String? = null,

    @Column(nullable = false)
    var name: String,

    @Column(name = "created_at", nullable = false)
    var createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(nullable = false)
    var active: Boolean = true
)
