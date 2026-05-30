package com.fiscal.compass.domain.usecase.sync

import com.fiscal.compass.domain.repository.UserRepository
import javax.inject.Inject

class SyncUsersUseCase @Inject constructor(
    private val userRepository: UserRepository
) : SyncEntityUseCase {
    override suspend fun execute(): Result<Unit> {
        return userRepository.sync()
    }
}
