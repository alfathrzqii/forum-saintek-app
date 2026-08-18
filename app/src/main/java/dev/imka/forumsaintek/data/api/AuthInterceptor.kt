package dev.imka.forumsaintek.data.api

import dev.imka.forumsaintek.data.local.datastore.UserSessionManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val sessionManager: UserSessionManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        
        // Skip auth header for login & register
        val path = originalRequest.url.encodedPath
        if (path.endsWith("authentications") && originalRequest.method == "POST" ||
            path.endsWith("users") && originalRequest.method == "POST"
        ) {
            return chain.proceed(originalRequest)
        }

        val token = runBlocking {
            sessionManager.getAccessToken()
        }

        val requestBuilder = originalRequest.newBuilder()
        if (!token.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer $token")
        }

        return chain.proceed(requestBuilder.build())
    }
}
