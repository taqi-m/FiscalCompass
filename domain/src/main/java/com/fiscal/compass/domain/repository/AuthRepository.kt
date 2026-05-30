package com.fiscal.compass.domain.repository

import com.fiscal.compass.domain.model.Resource
import com.fiscal.compass.domain.model.dto.UserInfo
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun loginUser(email: String, password: String): Resource<Result<String>>
    fun signUpUser(name: String, email: String, password: String): Flow<Resource<Result<String>>>
    fun logout(): Flow<Resource<String>>
    fun getCurrentUser(): UserInfo?
    fun isUserLoggedIn(): Boolean

    suspend fun getUserInfo(): Resource<UserInfo>
}


