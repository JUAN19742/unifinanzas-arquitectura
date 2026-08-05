package com.unifinanzas.finance.logging

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.slf4j.MDC
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

/**
 * Outermost filter (registered with HIGHEST_PRECEDENCE, see
 * RequestLoggingFilterConfig) — runs BEFORE Spring Security, so it logs
 * every request/response pair even when Security rejects it with 401/403
 * before it ever reaches a controller. Owns the MDC lifecycle: clears it at
 * the very end so nothing leaks into the next request on the same thread.
 */
@Component
class RequestLoggingFilter : OncePerRequestFilter() {

    private val log = LoggerFactory.getLogger(RequestLoggingFilter::class.java)

    override fun doFilterInternal(request: HttpServletRequest, response: HttpServletResponse, filterChain: FilterChain) {
        if (request.requestURI.startsWith("/actuator")) {
            filterChain.doFilter(request, response)
            return
        }
        log.info("event=http.request | msg=${request.method} ${request.requestURI}")
        try {
            filterChain.doFilter(request, response)
        } finally {
            if (MDC.get("sub") == null) {
                MDC.put("sub", currentSubFallback())
            }
            log.info("event=http.response | msg=${response.status} ${request.method} ${request.requestURI}")
            MDC.clear()
        }
    }

    private fun currentSubFallback(): String {
        val principal = SecurityContextHolder.getContext().authentication?.principal
        return if (principal is Jwt) principal.subject else "anonimo"
    }
}
