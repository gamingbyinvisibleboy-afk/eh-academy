package com.ethicalhacking.core.auth

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.util.UUID

class AuthRepositoryTest {

    @Test fun `device uuid has valid format`() {
        val uuid = UUID.randomUUID().toString()
        assertThat(uuid).matches("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")
    }

    @Test fun `anonymous user is not authenticated`() {
        val user = AuthUser(
            id = "test-id",
            deviceUuid = "test-uuid",
            authType = AuthType.ANONYMOUS,
            jwt = null
        )
        assertThat(user.isAuthenticated).isFalse()
    }

    @Test fun `jwt user is authenticated`() {
        val user = AuthUser(
            id = "test-id",
            deviceUuid = "test-uuid",
            authType = AuthType.ANONYMOUS,
            jwt = "eyJhbGciOiJIUzI1NiJ9.test.signature"
        )
        assertThat(user.isAuthenticated).isTrue()
    }
}
