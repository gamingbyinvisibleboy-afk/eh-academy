package com.ethicalhacking.core.auth

import okhttp3.Interceptor
import okhttp3.Response

/**
 * OkHttp interceptor — adds Authorization: Bearer <token> to every request.
 * Wire this into NetworkClient when auth is available.
 */
class JwtInterceptor(private val tokenProvider: () -> String?) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = tokenProvider()
        val request = if (token != null) {
            chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            chain.request()
        }
        return chain.proceed(request)
    }
}
