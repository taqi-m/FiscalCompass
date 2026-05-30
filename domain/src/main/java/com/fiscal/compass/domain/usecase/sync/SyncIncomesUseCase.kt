package com.fiscal.compass.domain.usecase.sync

import com.fiscal.compass.domain.repository.IncomeRepository
import javax.inject.Inject

class SyncIncomesUseCase @Inject constructor(
    private val incomeRepository: IncomeRepository
) : SyncEntityUseCase {
    override suspend fun execute(): Result<Unit> {
        return incomeRepository.sync()
    }
}
