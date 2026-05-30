package com.fiscal.compass.domain.usecase.sync

import com.fiscal.compass.domain.sync.SyncTriggerProvider
import javax.inject.Inject

class ForceSyncUseCase @Inject constructor(
    private val syncTriggerProvider: SyncTriggerProvider
) {
    operator fun invoke() = syncTriggerProvider.triggerManualSync()
}

