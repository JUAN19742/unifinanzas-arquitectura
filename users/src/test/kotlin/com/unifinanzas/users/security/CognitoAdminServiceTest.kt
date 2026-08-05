package com.unifinanzas.users.security

import org.junit.jupiter.api.Assertions.assertDoesNotThrow
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminDisableUserRequest
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminDisableUserResponse
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminEnableUserRequest
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminEnableUserResponse

class CognitoAdminServiceTest {

    private val cognitoClient: CognitoIdentityProviderClient = mock()
    private val cognitoAdminService = CognitoAdminService(cognitoClient, "us-east-1_TEST00000")

    @Test
    fun `setAccountEnabled true calls AdminEnableUser`() {
        whenever(cognitoClient.adminEnableUser(any<AdminEnableUserRequest>()))
            .thenReturn(AdminEnableUserResponse.builder().build())

        cognitoAdminService.setAccountEnabled("sub-1", true)

        verify(cognitoClient).adminEnableUser(any<AdminEnableUserRequest>())
    }

    @Test
    fun `setAccountEnabled false calls AdminDisableUser`() {
        whenever(cognitoClient.adminDisableUser(any<AdminDisableUserRequest>()))
            .thenReturn(AdminDisableUserResponse.builder().build())

        cognitoAdminService.setAccountEnabled("sub-1", false)

        verify(cognitoClient).adminDisableUser(any<AdminDisableUserRequest>())
    }

    @Test
    fun `setAccountEnabled swallows AWS errors instead of failing the request (graceful degradation)`() {
        whenever(cognitoClient.adminDisableUser(any<AdminDisableUserRequest>()))
            .thenThrow(RuntimeException("no AWS credentials configured"))

        // The whole point of this design: a missing/broken AWS setup must never break the
        // local status update — it only logs a warning. This must NOT throw.
        assertDoesNotThrow {
            cognitoAdminService.setAccountEnabled("sub-1", false)
        }
    }
}
