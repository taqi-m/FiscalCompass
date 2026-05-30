package com.fiscal.compass.domain.sync

/**
 * Represents the outcome of a full synchronization process.
 */
sealed class SyncResult {
    /**
     * All sync operations completed successfully.
     */
    object Success : SyncResult()

    /**
     * Some non-critical sync operations failed, but others succeeded.
     * @property errors List of exceptions encountered during sync.
     */
    data class PartialSuccess(val errors: List<Throwable>) : SyncResult()

    /**
     * A critical sync operation failed, halting the process or requiring a retry.
     * @property cause The exception that triggered the critical failure.
     */
    data class Error(val cause: Throwable) : SyncResult()
}
