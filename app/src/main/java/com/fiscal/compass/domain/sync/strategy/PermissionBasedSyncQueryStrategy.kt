package com.fiscal.compass.domain.sync.strategy

import android.util.Log
import com.google.firebase.firestore.Query
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Simplified SyncQueryStrategy for flat access model.
 * Always returns unfiltered queries to allow all users to access all data.
 */
@Singleton
class PermissionBasedSyncQueryStrategy @Inject constructor() : SyncQueryStrategy {

    override suspend fun buildDownloadQuery(baseQuery: Query, userId: String): Query {
        // Option A: All users can see and manage everything
        Log.d(TAG, "Building query for all users (Flat access model enabled)")
        return baseQuery
    }

    override suspend fun shouldFilterByUserId(): Boolean {
        return false // Never filter by userId in flat access model
    }

    companion object {
        private const val TAG = "SyncQueryStrategy"
    }
}

