package com.fiscal.compass.di

import com.fiscal.compass.domain.sync.SyncTriggerProvider
import com.fiscal.compass.domain.usecase.sync.SyncCategoriesUseCase
import com.fiscal.compass.domain.usecase.sync.SyncEntityUseCase
import com.fiscal.compass.infrastructure.worker.SyncScheduler
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SyncModule {

    @Binds
    @Singleton
    abstract fun bindSyncTriggerProvider(
        syncScheduler: SyncScheduler
    ): SyncTriggerProvider

    @Binds
    @Singleton
    abstract fun bindSyncCategoriesUseCase(useCase: SyncCategoriesUseCase): SyncEntityUseCase
    
    // Placeholder bindings for other sync use cases will be added here
}
