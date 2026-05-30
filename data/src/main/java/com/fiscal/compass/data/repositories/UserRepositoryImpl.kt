package com.fiscal.compass.data.repositories

import android.util.Log
import com.fiscal.compass.data.database.dao.UserDao
import com.fiscal.compass.data.database.model.UserEntity
import com.fiscal.compass.data.mappers.toUser
import com.fiscal.compass.data.mappers.toUserEntity
import com.fiscal.compass.domain.model.base.User
import com.fiscal.compass.domain.model.sync.SyncType
import com.fiscal.compass.domain.repository.UserRepository
import com.fiscal.compass.domain.sync.SyncTimestampManager
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.Date
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val firestore: FirebaseFirestore,
    private val timestampManager: SyncTimestampManager
): UserRepository {

    companion object {
        private const val TAG = "UserRepository"
        private const val COLLECTION_NAME = "users"
    }

    override suspend fun addUser(user: User) {
        userDao.insertUser(user.toUserEntity())
    }

    override suspend fun getLoggedInUser(): User? {
        val userId = userDao.getLoggedInUserId() ?: return null
        return userDao.getUserById(userId)?.toUser()
    }

    override suspend fun getUserId(): String? {
        return userDao.getLoggedInUserId()
    }

    override suspend fun getUsername(): String? {
        val userId = userDao.getLoggedInUserId() ?: return null
        return userDao.getUserById(userId)?.username
    }

    override suspend fun getEmail(): String? {
        val userId = userDao.getLoggedInUserId() ?: return null
        return userDao.getUserById(userId)?.email
    }

    override suspend fun isLoggedIn(): Boolean {
        return userDao.getLoggedInUserId() != null
    }

    override suspend fun markAsLoggedIn(userId: String) {
        userDao.markUserAsLoggedIn(userId, System.currentTimeMillis())
    }


    override suspend fun logout() {
        val currentUserId = getUserId()
        if (currentUserId != null) {
            userDao.clearUserLogin(currentUserId)
        }
    }

    override suspend fun addUserToDatabase(userId: String, username: String, email: String) {
        userDao.insertUser(UserEntity(userId, username, email))
    }
    
    override suspend fun syncAllUsersFromFirebase(): List<User> {
        return try {
            val usersSnapshot = firestore.collection(COLLECTION_NAME)
                .get()
                .await()
            
            val userEntities = usersSnapshot.documents.mapNotNull { doc ->
                doc.data?.toUserEntity(doc.id)
            }
            
            if (userEntities.isNotEmpty()) {
                userDao.insertUsers(userEntities)
            }
            
            userEntities.map { it.toUser() }
        } catch (e: Exception) {
            Log.e(TAG, "Error syncing users from Firebase", e)
            emptyList()
        }
    }
    
    override suspend fun getAllLocalUsers(): List<User> {
        return userDao.getAllUsersSync().map { it.toUser() }
    }
    
    override suspend fun insertUsers(users: List<User>) {
        userDao.insertUsers(users.map { it.toUserEntity() })
    }

    override suspend fun sync(): Result<Unit> {
        return try {
            // Users sync is primarily a PULL operation in this app's current logic
            val lastSync = timestampManager.getLastSyncTimestamp(SyncType.USERS)
            
            val remoteChanges = firestore.collection(COLLECTION_NAME)
                .whereGreaterThan("updatedAt", Timestamp(Date(lastSync)))
                .get()
                .await()

            if (!remoteChanges.isEmpty) {
                val userEntities = remoteChanges.documents.mapNotNull { doc ->
                    doc.data?.toUserEntity(doc.id)
                }
                if (userEntities.isNotEmpty()) {
                    userDao.insertUsers(userEntities)
                }
            }
            
            timestampManager.updateLastSyncTimestamp(SyncType.USERS)
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error syncing users", e)
            Result.failure(e)
        }
    }
}
