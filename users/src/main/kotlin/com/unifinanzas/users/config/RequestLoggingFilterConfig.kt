package com.unifinanzas.users.config

import com.unifinanzas.users.logging.RequestLoggingFilter
import org.springframework.boot.web.servlet.FilterRegistrationBean
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.Ordered

/**
 * Forces RequestLoggingFilter to run before Spring Security's own filter
 * chain — otherwise a request rejected with 401 would never reach our
 * filter and would go unlogged.
 */
@Configuration
class RequestLoggingFilterConfig(private val requestLoggingFilter: RequestLoggingFilter) {

    @Bean
    fun requestLoggingFilterRegistration(): FilterRegistrationBean<RequestLoggingFilter> {
        val registration = FilterRegistrationBean(requestLoggingFilter)
        registration.order = Ordered.HIGHEST_PRECEDENCE
        return registration
    }
}
