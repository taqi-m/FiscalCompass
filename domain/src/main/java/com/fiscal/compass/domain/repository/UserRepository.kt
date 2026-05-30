package com.fiscal.compass.domain.repository

import com.fiscal.compass.domain.model.base.User

interface UserRepository {

    suspend fun addUser(user: User)

    suspend fun getLoggedInUser(): User?

    suspend fun getUserId(): String?

    suspend fun getUsername(): String?

    suspend fun getEmail(): String?

    suspend fun isLoggedIn(): Boolean

    suspend fun markAsLoggedIn(userId: String)


    suspend fun logout()
    
    suspend fun addUserToDatabase(userId: String, username: String, email: String)
    
    /**
     * Fetches all users from Firebase Firestore and stores them in local database.
     * This is typically called during app initialization in admin mode.
     * 
     * @return List of User objects that were synced
     */
    suspend fun syncAllUsersFromFirebase(): List<User>
    
    /**
     * Gets all users from local database
     * 
     * @return List of all User objects in local database
     */
    suspend fun getAllLocalUsers(): List<User>
    
    /**
     * Inserts multiple users into local database
     * 
     * @param users List of User objects to insert
     */
    suspend fun insertUsers(users: List<User>)

    suspend fun sync(): Result<Unit>
}