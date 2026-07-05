package com.illareklab.demodata.data.remote

import com.illareklab.demodata.data.remote.model.RefreshTokenRequest
import com.illareklab.demodata.data.session.SessionManager
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator(
    private val sessionManagerProvider: () -> SessionManager?
) : Authenticator {

    override fun authenticate(
        route: Route?,
        response: Response
    ): Request? {
        val originalRequest = response.request
        val path = originalRequest.url.encodedPath

        val isAuthEndpoint = path.contains("/auth/")

        if (isAuthEndpoint) {
            return null
        }

        if (responseCount(response) >= 2) {
            return null
        }

        val sessionManager = sessionManagerProvider()
            ?: return null

        val currentRefreshToken = runBlocking {
            sessionManager.refreshToken.firstOrNull()
        } ?: return null

        val tokenResponse = runBlocking {
            val currentProjectSlug = sessionManager.projectSlug.firstOrNull()
                ?: NetworkConstants.DEFAULT_PROJECT_SLUG
            try {
                RetrofitClient.refreshApiService.refreshToken(
                    projectSlug = currentProjectSlug,
                    request = RefreshTokenRequest(
                        refreshToken = currentRefreshToken,
                        deviceId = sessionManager.getDeviceId()
                    )
                )
            } catch (e: Exception) {
                null
            }
        } ?: return null

        if (!tokenResponse.isSuccessful || tokenResponse.body() == null) {
            runBlocking {
                sessionManager.logout()
            }

            return null
        }

        val newTokens = tokenResponse.body()!!

        runBlocking {
            sessionManager.updateTokens(
                access = newTokens.accessToken,
                refresh = newTokens.refreshToken
            )
        }

        return originalRequest
            .newBuilder()
            .header("Authorization", "Bearer ${newTokens.accessToken}")
            .build()
    }

    private fun responseCount(
        response: Response
    ): Int {
        var count = 1
        var priorResponse = response.priorResponse

        while (priorResponse != null) {
            count++
            priorResponse = priorResponse.priorResponse
        }

        return count
    }
}