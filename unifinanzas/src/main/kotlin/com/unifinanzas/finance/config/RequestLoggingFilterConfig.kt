package com.unifinanzas.finance.config

import com.unifinanzas.finance.logging.RequestLoggingFilter
import org.springframework.boot.web.servlet.FilterRegistrationBean
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.Ordered

@Configuration
class RequestLoggingFilterConfig(private val requestLoggingFilter: RequestLoggingFilter) {

    @Bean
    fun requestLoggingFilterRegistration(): FilterRegistrationBean<RequestLoggingFilter> {
        val registration = FilterRegistrationBean(requestLoggingFilter)
        registration.order = Ordered.HIGHEST_PRECEDENCE
        return registration
    }
}
