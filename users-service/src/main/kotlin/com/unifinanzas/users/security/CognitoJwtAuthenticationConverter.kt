package com.unifinanzas.users.security

import org.springframework.core.convert.converter.Converter
import org.springframework.security.authentication.AbstractAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken
import org.springframework.stereotype.Component

/**
 * The role comes straight from Cognito Groups (the "cognito:groups" claim),
 * NOT from a database lookup. This is what makes the two microservices fully
 * independent for authorization: neither one has to call the other to find
 * out who is an admin.
 */
@Component
class CognitoJwtAuthenticationConverter : Converter<Jwt, AbstractAuthenticationToken> {

    override fun convert(jwt: Jwt): AbstractAuthenticationToken {
        val groups: List<String> = jwt.getClaimAsStringList("cognito:groups") ?: emptyList()
        val authorities = groups.map { SimpleGrantedAuthority("ROLE_$it") }
        return JwtAuthenticationToken(jwt, authorities)
    }
}
