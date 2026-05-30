package com.fiscal.compass.domain.usecase.sync

import com.fiscal.compass.domain.repository.ExpenseRepository
import javax.inject.Inject

class SyncExpensesUseCase @Inject constructor(
    private val expenseRepository: ExpenseRepository
) : SyncEntityUseCase {
    override suspend fun execute(): Result<Unit> {
        return expenseRepository.sync()
    }
}
