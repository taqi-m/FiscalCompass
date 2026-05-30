package com.fiscal.compass.data.managers

import com.fiscal.compass.domain.interfaces.TimestampProvider
import com.fiscal.compass.domain.sync.SyncTimestampManager

import javax.inject.Inject

class SyncTimestampManagerImpl @Inject constructor(
    private val syncTimestampManager: SyncTimestampManager
) : TimestampProvider {
    override fun updateLastSyncTimestamp(syncType: com.fiscal.compass.domain.model.sync.SyncType) {
        syncTimestampManager.updateLastSyncTimestamp(syncType)
    }

    override fun getLastSyncInfo(): com.fiscal.compass.domain.model.sync.SyncInfo {
        return syncTimestampManager.getLastSyncInfo()
    }

    override fun resetTimestamps() {
        syncTimestampManager.resetAllTimestamps()
    }
}