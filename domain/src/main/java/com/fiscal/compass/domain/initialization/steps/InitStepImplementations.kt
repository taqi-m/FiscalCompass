package com.fiscal.compass.domain.initialization.steps

import com.fiscal.compass.domain.model.sync.SyncType
import com.fiscal.compass.domain.sync.SyncDependencyManager
import com.fiscal.compass.domain.sync.SyncTriggerProvider
import javax.inject.Inject

/**
 * Initialization step for Users.
 * Users are critical data that must be initialized before other data.
 */
class UsersInitStep @Inject constructor(
    private val syncManager: SyncTriggerProvider,
    private val dependencyManager: SyncDependencyManager
) : InitializationStep {
    override fun getStepName(): String = "Initializing users"

    override fun getSyncType(): SyncType = SyncType.USERS


    override suspend fun shouldExecute(): Boolean {
        return !dependencyManager.isInitialized(SyncType.USERS)
    }

    override suspend fun execute() {

//        syncManager.triggerManualSync()
    }

    override suspend fun markAsComplete() {
        dependencyManager.markAsInitialized(SyncType.USERS)
    }

}

/**
 * Initialization step for Categories.
 * Categories are critical data that must be initialized before dependent data.
 */
class CategoriesInitStep @Inject constructor(
    private val syncManager: SyncTriggerProvider,
    private val dependencyManager: SyncDependencyManager
) : InitializationStep {
    
    override fun getStepName(): String = "Initializing categories"
    
    override fun getSyncType(): SyncType = SyncType.CATEGORIES
    
    override suspend fun shouldExecute(): Boolean {
        return !dependencyManager.isInitialized(SyncType.CATEGORIES)
    }
    
    override suspend fun execute() {
        
//        syncManager.triggerManualSync()
    }
    
    override suspend fun markAsComplete() {
        dependencyManager.markAsInitialized(SyncType.CATEGORIES)
    }
}

/**
 * Initialization step for Persons.
 * Persons are critical data needed before transactions can be initialized.
 */
class PersonsInitStep @Inject constructor(
    private val syncManager: SyncTriggerProvider,
    private val dependencyManager: SyncDependencyManager
) : InitializationStep {
    
    override fun getStepName(): String = "Initializing persons"
    
    override fun getSyncType(): SyncType = SyncType.PERSONS
    
    override suspend fun shouldExecute(): Boolean {
        return !dependencyManager.isInitialized(SyncType.PERSONS)
    }
    
    override suspend fun execute() {
        
//        syncManager.triggerManualSync()
    }
    
    override suspend fun markAsComplete() {
        dependencyManager.markAsInitialized(SyncType.PERSONS)
    }
}

/**
 * Initialization step for Expenses.
 * Expenses depend on Categories and Persons being initialized first.
 */
class ExpensesInitStep @Inject constructor(
    private val syncManager: SyncTriggerProvider,
) : InitializationStep {
    
    override fun getStepName(): String = "Synchronizing expenses"
    
    override fun getSyncType(): SyncType = SyncType.EXPENSES
    
    override suspend fun shouldExecute(): Boolean {
        // Expenses are always synchronized (dependency manager handles prerequisites)
        return true
    }
    
    override suspend fun execute() {
        
//        syncManager.triggerManualSync()
    }
    
    override suspend fun markAsComplete() {
        // Expenses don't need persistent initialization flag
        // They sync on every app start if needed
    }
}

/**
 * Initialization step for Incomes.
 * Incomes depend on Categories and Persons being initialized first.
 */
class IncomesInitStep @Inject constructor(
    private val syncManager: SyncTriggerProvider
) : InitializationStep {
    
    override fun getStepName(): String = "Synchronizing incomes"
    
    override fun getSyncType(): SyncType = SyncType.INCOMES
    
    override suspend fun shouldExecute(): Boolean {
        // Incomes are always synchronized (dependency manager handles prerequisites)
        return true
    }
    
    override suspend fun execute() {
        
//        syncManager.triggerManualSync()
    }
    
    override suspend fun markAsComplete() {
        // Incomes don't need persistent initialization flag
        // They sync on every app start if needed
    }
}
