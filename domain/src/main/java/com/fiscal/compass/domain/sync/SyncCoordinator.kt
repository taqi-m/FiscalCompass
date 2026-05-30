package com.fiscal.compass.domain.sync

import com.fiscal.compass.domain.model.sync.SyncType
import com.fiscal.compass.domain.usecase.sync.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncCoordinator @Inject constructor(
    private val syncUsersUseCase: SyncUsersUseCase,
    private val syncCategoriesUseCase: SyncCategoriesUseCase,
    private val syncPersonsUseCase: SyncPersonsUseCase,
    private val syncExpensesUseCase: SyncExpensesUseCase,
    private val syncIncomesUseCase: SyncIncomesUseCase,
    private val dependencyManager: SyncDependencyManager
) {
    /**
     * Orchestrates the sequential execution of sync use cases based on priority.
     * Collects failures for independent data types while gating dependent types on critical failures.
     */
    suspend fun syncAll(): SyncResult {
        val order = dependencyManager.getRequiredInitializationOrder()
        val failures = mutableListOf<Throwable>()
        var hasCriticalFailure = false

        for (type in order) {
            // Check if we should skip due to a prior critical failure
            if (hasCriticalFailure && isDependentType(type)) {
                continue
            }

            val result = executeSync(type)
            result.onFailure { error ->
                failures.add(error)
                if (isCriticalType(type)) {
                    hasCriticalFailure = true
                }
            }
        }

        return when {
            hasCriticalFailure -> {
                // Return the first critical error encountered to trigger retry logic correctly
                SyncResult.Error(failures.first { isCriticalError(it) } )
            }
            failures.isNotEmpty() -> {
                SyncResult.PartialSuccess(failures)
            }
            else -> {
                SyncResult.Success
            }
        }
    }

    private fun isCriticalType(type: SyncType): Boolean = 
        type == SyncType.USERS || type == SyncType.CATEGORIES

    private fun isDependentType(type: SyncType): Boolean = 
        type == SyncType.EXPENSES || type == SyncType.INCOMES

    private fun isCriticalError(throwable: Throwable): Boolean {
        // This can be expanded to check specific exception types if needed
        return true 
    }

    private suspend fun executeSync(type: SyncType): Result<Unit> = when (type) {
        SyncType.USERS -> syncUsersUseCase.execute()
        SyncType.CATEGORIES -> syncCategoriesUseCase.execute()
        SyncType.PERSONS -> syncPersonsUseCase.execute()
        SyncType.EXPENSES -> syncExpensesUseCase.execute()
        SyncType.INCOMES -> syncIncomesUseCase.execute()
        else -> Result.success(Unit)
    }
}
