package com.fiscal.compass.domain.network

import kotlinx.coroutines.flow.Flow

interface INetworkManager {
    /**
     * Check current network state synchronously
     */
    fun isOnline(): Boolean
    fun hasNetworkStatePermission(): Boolean
}