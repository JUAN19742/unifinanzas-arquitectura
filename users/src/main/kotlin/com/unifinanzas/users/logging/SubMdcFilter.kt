package com.unifinanzas.users.logging

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.MDC
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

/**
 * Wired INSIDE the Spring Security filter chain, right after JWT
 * authentication (see SecurityConfig) — by the time this runs, the token has
 * already been validated, so "sub" is available for every log line the
 * controller/service layer writes during this request. Does NOT clear MDC
 * itself; RequestLoggingFilter (the outer filter) owns that.
 */
@Component
class SubMdcFilter : OncePerRequestFilter() {

    override fun doFilterInternal(request: HttpServletRequest, response: HttpServletResponse, filterChain: FilterChain) {
        val principal = SecurityContextHolder.getContext().authentication?.principal
        val sub = if (principal is Jwt) principal.subject else "anonimo"
        MDC.put("sub", sub)
        filterChain.doFilter(request, response)
    }
}
