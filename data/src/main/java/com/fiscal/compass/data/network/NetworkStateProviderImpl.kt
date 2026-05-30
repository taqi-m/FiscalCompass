package com.fiscal.compass.data.network

import com.fiscal.compass.data.managers.NetworkManager
import com.fiscal.compass.domain.interfaces.NetworkStateProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NetworkStateProviderImpl @Inject constructor(
    private val networkManager: NetworkManager,
    private val coroutineScope: CoroutineScope
) : NetworkStateProvider {

    override val networkStateFlow: StateFlow<Boolean> = networkManager.networkStateFlow
        .stateIn(
            scope = coroutineScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = networkManager.isOnline()
        )

    override fun isOnline(): Boolean = networkManager.isOnline()
}