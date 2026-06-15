package com.ethicalhacking.core.network

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test

class NetworkResultTest {

    @Test fun `safeApiCall wraps success`() = runTest {
        val result = safeApiCall { "hello" }
        assertThat(result).isInstanceOf(NetworkResult.Success::class.java)
        assertThat((result as NetworkResult.Success).data).isEqualTo("hello")
    }

    @Test fun `safeApiCall wraps exception`() = runTest {
        val result = safeApiCall<String> { throw RuntimeException("network failure") }
        assertThat(result).isInstanceOf(NetworkResult.Error::class.java)
        assertThat((result as NetworkResult.Error).message).contains("network failure")
    }

    @Test fun `NetworkResult Success is not Error`() {
        val result: NetworkResult<Int> = NetworkResult.Success(42)
        assertThat(result is NetworkResult.Error).isFalse()
    }
}
