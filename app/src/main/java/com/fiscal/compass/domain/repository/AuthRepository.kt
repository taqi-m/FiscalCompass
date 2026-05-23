package com.fiscal.compass.domain.repository

import com.fiscal.compass.domain.model.Resource
import com.fiscal.compass.domain.model.dto.UserInfo
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun loginUser(email: String, password: String): Resource<AuthResult>
    fun signUpUser(name: String, email: String, password: String): Flow<Resource<AuthResult>>
    fun logout(): Flow<Resource<String>>
    fun getCurrentUser(): FirebaseUser?
    fun isUserLoggedIn(): Boolean

    suspend fun getUserInfo(): Resource<UserInfo>
}


