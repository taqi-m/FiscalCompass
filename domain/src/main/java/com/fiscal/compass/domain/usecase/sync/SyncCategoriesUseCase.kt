package com.fiscal.compass.domain.usecase.sync

import com.fiscal.compass.domain.repository.CategoryRepository
import javax.inject.Inject

/**
 * Use case responsible for triggering the category synchronization process.
 */
class SyncCategoriesUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository
) : SyncEntityUseCase {

    override suspend fun execute(): Result<Unit> {
        return categoryRepository.sync()
    }
}
