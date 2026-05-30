package com.fiscal.compass.ui.screens.sync

sealed class SyncEvent {
    object ForceSync : SyncEvent()
}