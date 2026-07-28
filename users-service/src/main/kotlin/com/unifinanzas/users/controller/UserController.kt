package com.unifinanzas.users.controller

import com.unifinanzas.users.dto.UserResponse
import com.unifinanzas.users.service.UserService
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/users")
class UserController(private val userService: UserService) {

    /**
     * "sub" is always present, in every Cognito token. "email" is NOT
     * guaranteed here — this endpoint is meant to be called with an
     * access_token, which by default doesn't carry the email claim (only
     * id_token does). That's expected: email may legitimately come back null.
     */
    @GetMapping("/me")
    fun me(@AuthenticationPrincipal jwt: Jwt): UserResponse {
        val sub = jwt.subject
        val email = jwt.getClaimAsString("email")
        val name = jwt.getClaimAsString("username") ?: jwt.getClaimAsString("name") ?: sub
        return userService.getOrCreateProfile(sub, email, name)
    }
}
