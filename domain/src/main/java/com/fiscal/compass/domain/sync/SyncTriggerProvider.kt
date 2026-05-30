package com.fiscal.compass.domain.sync

interface SyncTriggerProvider {
    fun triggerManualSync()
    fun schedulePeriodicSync(intervalHours: Long = 3)
    fun triggerDataChangeSync()
}