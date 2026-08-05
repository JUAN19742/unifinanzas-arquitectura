package com.unifinanzas.users.config

import com.unifinanzas.users.logging.SubMdcFilter
import com.unifinanzas.users.security.CognitoJwtAuthenticationConverter
import com.unifinanzas.users.security.CustomAccessDeniedHandler
import com.unifinanzas.users.security.CustomAuthenticationEntryPoint
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter
import org.springframework.security.web.SecurityFilterChain

/**
 * Pure Resource Server: this service never issues or requests a token, it
 * only validates the ones that arrive (signature + expiration, checked
 * automatically against Cognito's public keys). No login endpoint lives here.
 */
@Configuration
@EnableWebSecurity
class SecurityConfig(
    private val cognitoJwtAuthenticationConverter: CognitoJwtAuthenticationConverter,
    private val customAuthenticationEntryPoint: CustomAuthenticationEntryPoint,
    private val customAccessDeniedHandler: CustomAccessDeniedHandler,
    private val subMdcFilter: SubMdcFilter
) {
    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .csrf { it.disable() }
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .exceptionHandling {
                it.authenticationEntryPoint(customAuthenticationEntryPoint)
                it.accessDeniedHandler(customAccessDeniedHandler)
            }
            .authorizeHttpRequests {
                it.requestMatchers("/actuator/health").permitAll()
                it.requestMatchers("/admin/**").hasRole("ADMIN")
                it.anyRequest().authenticated()
            }
            .oauth2ResourceServer { oauth2 ->
                oauth2.jwt { jwt -> jwt.jwtAuthenticationConverter(cognitoJwtAuthenticationConverter) }
            }
            // Runs right after the JWT is validated, so "sub" is in MDC for
            // every log line the controller/service layer writes.
            .addFilterAfter(subMdcFilter, BearerTokenAuthenticationFilter::class.java)
        return http.build()
    }
}
