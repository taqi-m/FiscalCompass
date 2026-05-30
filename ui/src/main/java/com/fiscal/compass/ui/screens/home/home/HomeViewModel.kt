package com.fiscal.compass.ui.screens.home.home

import androidx.lifecycle.ViewModel
import com.fiscal.compass.domain.service.analytics.AnalyticsEvent
import com.fiscal.compass.domain.service.analytics.AnalyticsService
import com.fiscal.compass.ui.screens.category.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val analyticsService: AnalyticsService
): ViewModel() {

    private val _state = MutableStateFlow(HomeScreenState())
    val state: StateFlow<HomeScreenState> = _state.asStateFlow()

    init {
        _state.update { it.copy(uiState = UiState.Loading) }
        analyticsService.logEvent(AnalyticsEvent.HomeViewed)
        _state.update { it.copy(uiState = UiState.Idle) }
    }

    fun onEvent(event: HomeEvent) {
        // No events currently — FAB config is derived synchronously in HomeScreen
    }
}
