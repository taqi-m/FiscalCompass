package com.fiscal.compass.domain.usecase.sync

import com.fiscal.compass.domain.repository.PersonRepository
import javax.inject.Inject

class SyncPersonsUseCase @Inject constructor(
    private val personRepository: PersonRepository
) : SyncEntityUseCase {
    override suspend fun execute(): Result<Unit> {
        return personRepository.sync()
    }
}
