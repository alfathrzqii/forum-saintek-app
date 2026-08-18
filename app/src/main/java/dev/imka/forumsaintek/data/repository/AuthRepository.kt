package dev.imka.forumsaintek.data.repository

import dev.imka.forumsaintek.data.api.ForumApiService
import dev.imka.forumsaintek.data.local.datastore.UserSessionManager
import dev.imka.forumsaintek.data.model.LoginRequest
import dev.imka.forumsaintek.data.model.RefreshTokenRequest
import dev.imka.forumsaintek.data.model.RegisterRequest
import dev.imka.forumsaintek.domain.model.User
import kotlinx.coroutines.flow.Flow
import org.json.JSONObject

class AuthRepository(
    private val apiService: ForumApiService,
    private val sessionManager: UserSessionManager
) {
    val currentUserFlow: Flow<User?> = sessionManager.currentUserFlow
    val accessTokenFlow: Flow<String?> = sessionManager.accessTokenFlow

    suspend fun login(username: String, password: String): Result<User> {
        return try {
            val response = apiService.login(LoginRequest(username = username, password = password))
            if (response.isSuccessful && response.body()?.data != null) {
                val tokens = response.body()!!.data!!
                val accessToken = tokens.accessToken ?: return Result.failure(Exception("Access token is missing"))
                val refreshToken = tokens.refreshToken ?: ""
                sessionManager.saveTokens(accessToken, refreshToken)

                // Fetch user profile
                val userProfileResponse = apiService.getCurrentUser()
                if (userProfileResponse.isSuccessful && userProfileResponse.body()?.data?.user != null) {
                    val userDto = userProfileResponse.body()!!.data!!.user!!
                    val user = User(
                        id = userDto.id ?: "",
                        username = userDto.username ?: username,
                        fullName = userDto.fullName ?: userDto.username ?: username,
                        email = userDto.email ?: "",
                        prodi = userDto.prodi ?: "",
                        role = userDto.role ?: "USER",
                        createdAt = userDto.createdAt ?: ""
                    )
                    sessionManager.saveUser(user)
                    Result.success(user)
                } else {
                    // Fallback basic user from login username
                    val fallbackUser = User(
                        id = "",
                        username = username,
                        fullName = username,
                        email = "",
                        prodi = "",
                        role = "USER",
                        createdAt = ""
                    )
                    sessionManager.saveUser(fallbackUser)
                    Result.success(fallbackUser)
                }
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string()) ?: "Login failed"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(
        email: String,
        username: String,
        password: String,
        fullName: String,
        prodi: String
    ): Result<String> {
        return try {
            val response = apiService.register(
                RegisterRequest(
                    email = email,
                    username = username,
                    password = password,
                    fullName = fullName,
                    prodi = prodi
                )
            )
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Registrasi berhasil")
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string()) ?: "Registrasi gagal"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout(): Result<Unit> {
        return try {
            val refreshToken = sessionManager.getRefreshToken()
            if (!refreshToken.isNullOrBlank()) {
                apiService.logout(RefreshTokenRequest(refreshToken = refreshToken))
            }
            sessionManager.clearSession()
            Result.success(Unit)
        } catch (e: Exception) {
            sessionManager.clearSession()
            Result.success(Unit)
        }
    }

    suspend fun fetchCurrentUser(): Result<User> {
        return try {
            val response = apiService.getCurrentUser()
            if (response.isSuccessful && response.body()?.data?.user != null) {
                val userDto = response.body()!!.data!!.user!!
                val user = User(
                    id = userDto.id ?: "",
                    username = userDto.username ?: "",
                    fullName = userDto.fullName ?: userDto.username ?: "",
                    email = userDto.email ?: "",
                    prodi = userDto.prodi ?: "",
                    role = userDto.role ?: "USER",
                    createdAt = userDto.createdAt ?: ""
                )
                sessionManager.saveUser(user)
                Result.success(user)
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string()) ?: "Failed to fetch user"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parseErrorMessage(errorBody: String?): String? {
        if (errorBody.isNullOrBlank()) return null
        return try {
            val json = JSONObject(errorBody)
            json.optString("message").takeIf { it.isNotBlank() }
        } catch (e: Exception) {
            null
        }
    }
}
