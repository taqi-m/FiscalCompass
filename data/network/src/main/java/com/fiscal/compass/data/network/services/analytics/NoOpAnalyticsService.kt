package com.fiscal.compass.data.network.services.analytics

import com.fiscal.compass.core.common.models.AnalyticsEvent
import com.fiscal.compass.domain.service.analytics.AnalyticsService
import javax.inject.Inject

/**
 * No-op implementation of AnalyticsService for dev builds.
 * Logs events to Logcat for debugging but doesn't send to Firebase.
 */
class NoOpAnalyticsService @Inject constructor() : AnalyticsService {

    companion object {
        private const val TAG = "NoOpAnalytics"
    }

    override fun logEvent(event: AnalyticsEvent) {
    }

    override fun logScreenView(screenName: String, screenClass: String?) {
    }

    override fun setUserId(userId: String?) {
    }

    override fun setUserProperty(name: String, value: String?) {
    }

    override fun resetAnalyticsData() {
    }
}

