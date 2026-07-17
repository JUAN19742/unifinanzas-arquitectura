package com.unifinanzas.users.security

import org.springframework.core.convert.converter.Converter
import org.springframework.security.authentication.AbstractAuthenticationToken
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken
import org.springframework.stereotype.Component

/**
 * First version: just proves the token is valid and lets the request through
 * as authenticated, with no specific authorities yet. Role-based authorization
 * (Cognito Groups) comes in a later iteration.
 */
@Component
class CognitoJwtAuthenticationConverter : Converter<Jwt, AbstractAuthenticationToken> {

    override fun convert(jwt: Jwt): AbstractAuthenticationToken {
        return JwtAuthenticationToken(jwt, emptyList())
    }
}
