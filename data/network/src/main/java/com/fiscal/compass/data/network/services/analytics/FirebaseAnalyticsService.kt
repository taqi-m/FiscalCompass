package com.fiscal.compass.data.network.services.analytics

import android.os.Bundle
import android.util.Log
import com.fiscal.compass.core.common.models.AnalyticsEvent
import com.fiscal.compass.core.common.models.AnalyticsParams
import com.fiscal.compass.domain.service.analytics.AnalyticsService
import com.google.firebase.analytics.FirebaseAnalytics
import javax.inject.Inject

/**
 * Extension function to convert AnalyticsParams to Android Bundle
 */
private fun AnalyticsParams.toBundle(): Bundle {
    val bundle = Bundle()

    keys().forEach { key ->
        when {
            getString(key) != null -> bundle.putString(key, getString(key))
            getInt(key) != null -> bundle.putInt(key, getInt(key)!!)
            getLong(key) != null -> bundle.putLong(key, getLong(key)!!)
            getDouble(key) != null -> bundle.putDouble(key, getDouble(key)!!)
            getBoolean(key) != null -> bundle.putBoolean(key, getBoolean(key)!!)
        }
    }

    return bundle
}

/**
 * Production implementation of AnalyticsService using Firebase Analytics.
 */
class FirebaseAnalyticsService @Inject constructor(
    private val firebaseAnalytics: FirebaseAnalytics
) : AnalyticsService {

    companion object {
        private const val TAG = "FirebaseAnalytics"
    }

    override fun logEvent(event: AnalyticsEvent) {
        firebaseAnalytics.logEvent(event.eventName, event.params.toBundle())
        Log.d(TAG, "Event logged: ${event.eventName}")
    }

    override fun logScreenView(screenName: String, screenClass: String?) {
        val params = Bundle().apply {
            putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
            screenClass?.let { putString(FirebaseAnalytics.Param.SCREEN_CLASS, it) }
        }
        firebaseAnalytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, params)
        Log.d(TAG, "Screen view logged: $screenName")
    }

    override fun setUserId(userId: String?) {
        firebaseAnalytics.setUserId(userId)
        Log.d(TAG, "User ID set: ${userId ?: "null"}")
    }

    override fun setUserProperty(name: String, value: String?) {
        firebaseAnalytics.setUserProperty(name, value)
        Log.d(TAG, "User property set: $name = ${value ?: "null"}")
    }

    override fun resetAnalyticsData() {
        firebaseAnalytics.resetAnalyticsData()
        Log.d(TAG, "Analytics data reset")
    }
}