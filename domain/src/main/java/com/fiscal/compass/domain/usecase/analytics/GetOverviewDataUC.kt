package com.fiscal.compass.domain.usecase.analytics

import com.fiscal.compass.domain.model.Resource
import com.fiscal.compass.domain.model.dto.UserInfo
import com.fiscal.compass.domain.repository.AuthRepository
import javax.inject.Inject

class GetOverviewDataUC @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(): UserInfo {
        val emptyInfo = UserInfo(userName = "N/A", email = "N/A", uid = "")
        return when (val userResource = authRepository.getUserInfo()) {
            is Resource.Success -> {
                userResource.data ?: emptyInfo
            }

            is Resource.Error -> {
                emptyInfo.copy("Error", "Error", "")
            }

            is Resource.Loading -> {
                emptyInfo
            }
        }
    }
    
    companion object {
        private const val TAG = "GetOverviewDataUC"
    }
}