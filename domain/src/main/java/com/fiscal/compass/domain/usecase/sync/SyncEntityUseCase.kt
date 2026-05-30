package com.fiscal.compass.domain.usecase.sync

/**
 * Base interface for all entity-specific sync operations.
 */
interface SyncEntityUseCase {
    suspend fun execute(): Result<Unit>
}
