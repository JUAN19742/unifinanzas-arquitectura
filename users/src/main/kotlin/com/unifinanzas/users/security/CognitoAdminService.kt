package com.unifinanzas.users.security

import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminDisableUserRequest
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminEnableUserRequest

/**
 * Wraps the ONLY AWS admin action this whole service performs: enabling or
 * disabling a Cognito account. Every other request (including validating
 * every incoming token) needs zero AWS credentials. If credentials aren't
 * configured, this fails gracefully — the local "active" flag still gets
 * updated, it just logs a warning that Cognito itself wasn't touched.
 */
@Service
class CognitoAdminService(
    private val cognitoClient: CognitoIdentityProviderClient,
    @Value("\${aws.cognito.user-pool-id}") private val userPoolId: String
) {
    private val log = LoggerFactory.getLogger(CognitoAdminService::class.java)

    /** [username] is Cognito's internal identifier for the account — we pass the "sub" here. */
    fun setAccountEnabled(username: String, enabled: Boolean) {
        try {
            if (enabled) {
                cognitoClient.adminEnableUser(
                    AdminEnableUserRequest.builder().userPoolId(userPoolId).username(username).build()
                )
                log.info("Cognito account enabled for user [{}]", username)
            } else {
                cognitoClient.adminDisableUser(
                    AdminDisableUserRequest.builder().userPoolId(userPoolId).username(username).build()
                )
                log.info("Cognito account disabled for user [{}]", username)
            }
        } catch (ex: Exception) {
            log.warn(
                "Could not update Cognito account status for [{}] — check AWS credentials. " +
                    "Local status was updated regardless. Cause: {}",
                username, ex.message
            )
        }
    }
}
