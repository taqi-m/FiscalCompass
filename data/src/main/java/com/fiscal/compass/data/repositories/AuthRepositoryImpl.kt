package com.fiscal.compass.data.repositories

import com.fiscal.compass.core.common.util.DateTimeUtil
import com.fiscal.compass.domain.model.Resource
import com.fiscal.compass.domain.model.base.User
import com.fiscal.compass.domain.model.dto.UserInfo
import com.fiscal.compass.domain.repository.AppPreferenceRepository
import com.fiscal.compass.domain.repository.AuthRepository
import com.fiscal.compass.domain.repository.UserRepository
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firebaseFirestore: FirebaseFirestore,
    private val userRepository: UserRepository,
    private val appPreferences: AppPreferenceRepository
) : AuthRepository {

    override suspend fun loginUser(email: String, password: String): Resource<Result<String>> {
        try {
            val currentTimestamp = Timestamp.now().toDate().time
            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val user = result.user ?: return Resource.Error("Authentication failed: User is null")
            val uuid = user.uid
            val userInfo = firebaseFirestore.collection("users")
                .document(uuid)
                .get().await()
            val userName = userInfo.getString("name")
            val userEmail = userInfo.getString("email")
            if (userName != null && userEmail != null) {
                appPreferences.setUserLoggedIn(true)
                appPreferences.setUserInfo(userName, userEmail)
                userRepository.addUser(
                    User(uuid, userName, userEmail, lastLoginAt = DateTimeUtil.timestampToDate(currentTimestamp))
                )
                return (Resource.Success(Result.success("Login successful")))
            } else {
                return (Resource.Error("User data is incomplete"))
            }
        } catch (e: Exception) {
            return (Resource.Error(e.message ?: "An error occurred during login"))
        }
    }

    override fun signUpUser(
        name: String, email: String, password: String
    ): Flow<Resource<Result<String>>> = flow {
        emit(Resource.Loading())
        val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
        val uuid = result.user?.uid ?: throw IllegalStateException("Failed to get user UID")
        val user = hashMapOf(
            "name" to name,
            "email" to email
        )
        firebaseFirestore.collection("users").document(uuid).set(user).await()
        emit(Resource.Success(Result.success(uuid)))
    }.catch { e ->
        emit(Resource.Error(e.message ?: "An error occurred during sign up"))
    }

    override fun logout(): Flow<Resource<String>> = flow {
        try {
            // Clear the local database user login tracking
            userRepository.logout()
            // Sign out from Firebase
            firebaseAuth.signOut()
        } catch (e: Exception) {
            e.printStackTrace()
            emit(Resource.Error(e.message ?: "An error occurred during sign out"))
        } finally {
            appPreferences.setUserLoggedIn(false)
            emit(Resource.Success("User logged out successfully"))
        }
    }

    override fun getCurrentUser(): UserInfo? = firebaseAuth.currentUser?.let {
        UserInfo(
            userName = appPreferences.getUserInfo().first,
            email = appPreferences.getUserInfo().second,
            uid = it.uid
        )
    }

    override fun isUserLoggedIn(): Boolean {
        return appPreferences.isUserLoggedIn()
    }

    override suspend fun getUserInfo(): Resource<UserInfo> {
        try {
            // Get current user's UUID
            val uuid = firebaseAuth.currentUser?.uid
            if (uuid.isNullOrEmpty()) {
                return Resource.Error("User not logged in")
            }

            // Attempt to get user info from cache
            val cachedInfo = appPreferences.getUserInfo()
            if (cachedInfo.first != "User" || cachedInfo.second.isNotEmpty()) {
                return Resource.Success(
                    UserInfo(
                        userName = cachedInfo.first, email = cachedInfo.second, uid = uuid,
                    )
                )
            }

            // If cache is empty, fetch from Firestore
            val document = firebaseFirestore.collection("users").document(uuid).get().await()
            if (!document.exists()) {
                return Resource.Error("User document does not exist")
            }
            val userInfo = UserInfo(
                userName = document.getString("name") ?: "Unknown",
                email = document.getString("email") ?: "Unknown",
                profilePicUrl = document.getString("profilePictureUrl"),
                uid = uuid
            )
            return Resource.Success(userInfo)
        } catch (e: Exception) {
            return Resource.Error(e.message ?: "An error occurred while fetching user info")
        }
    }

}

