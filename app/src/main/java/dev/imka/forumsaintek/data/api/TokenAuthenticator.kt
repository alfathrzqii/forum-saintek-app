package dev.imka.forumsaintek.data.api

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dev.imka.forumsaintek.data.local.datastore.UserSessionManager
import dev.imka.forumsaintek.data.model.ApiResponse
import dev.imka.forumsaintek.data.model.AuthTokensDto
import dev.imka.forumsaintek.data.model.RefreshTokenRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator(
    private val sessionManager: UserSessionManager,
    private val gson: Gson
) : Authenticator {

    private val refreshClient = OkHttpClient.Builder().build()

    override fun authenticate(route: Route?, response: Response): Request? {
        // Prevent infinite loops if authentication endpoint itself returns 401
        val path = response.request.url.encodedPath
        if (path.contains("authentications")) {
            return null
        }

        // Only retry once per response chain
        if (responseCount(response) >= 2) {
            return null
        }

        synchronized(this) {
            val currentToken = runBlocking { sessionManager.getAccessToken() }
            val requestToken = response.request.header("Authorization")?.removePrefix("Bearer ")?.trim()

            // If token has already been refreshed by another concurrent request
            if (!currentToken.isNullOrBlank() && currentToken != requestToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentToken")
                    .build()
            }

            val refreshToken = runBlocking { sessionManager.getRefreshToken() } ?: return null
            val baseUrl = runBlocking { sessionManager.getBaseUrl() }

            return try {
                val refreshRequestBody = gson.toJson(RefreshTokenRequest(refreshToken))
                    .toRequestBody("application/json; charset=utf-8".toMediaType())

                val refreshUrl = if (baseUrl.endsWith("/")) "${baseUrl}authentications" else "$baseUrl/authentications"
                val refreshRequest = Request.Builder()
                    .url(refreshUrl)
                    .put(refreshRequestBody)
                    .build()

                val refreshResponse = refreshClient.newCall(refreshRequest).execute()
                if (refreshResponse.isSuccessful) {
                    val responseBody = refreshResponse.body?.string()
                    val type = object : TypeToken<ApiResponse<AuthTokensDto>>() {}.type
                    val apiResponse: ApiResponse<AuthTokensDto>? = gson.fromJson(responseBody, type)
                    val newAccessToken = apiResponse?.data?.accessToken

                    if (!newAccessToken.isNullOrBlank()) {
                        runBlocking {
                            sessionManager.saveTokens(newAccessToken)
                        }
                        response.request.newBuilder()
                            .header("Authorization", "Bearer $newAccessToken")
                            .build()
                    } else {
                        runBlocking { sessionManager.clearSession() }
                        null
                    }
                } else {
                    runBlocking { sessionManager.clearSession() }
                    null
                }
            } catch (e: Exception) {
                null
            }
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
