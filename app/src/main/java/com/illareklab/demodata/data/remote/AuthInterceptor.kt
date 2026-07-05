package com.illareklab.demodata.data.remote

import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenProvider: () -> String?
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath

        val isPublicAuthEndpoint =
            path.endsWith("/auth/login") ||
                    path.endsWith("/auth/register") ||
                    path.endsWith("/auth/google") ||
                    path.endsWith("/auth/refresh-token")

        if (isPublicAuthEndpoint) {
            return chain.proceed(originalRequest)
        }

        val token = tokenProvider()
            ?.takeIf { it.isNotBlank() }

        if (token == null) {
            return chain.proceed(originalRequest)
        }

        val authorizedRequest = originalRequest
            .newBuilder()
            .header("Authorization", "Bearer $token")
            .build()

        return chain.proceed(authorizedRequest)
    }
}