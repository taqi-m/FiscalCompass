package com.fiscal.compass.data.network.services.crashlytics

import com.fiscal.compass.domain.service.crashlytics.CrashlyticsService
import javax.inject.Inject

/**
 * No-op implementation of CrashlyticsService for dev builds.
 * Logs to Logcat for debugging but doesn't send to Firebase.
 */
class NoOpCrashlyticsService @Inject constructor() : CrashlyticsService {

    companion object {
        private const val TAG = "NoOpCrashlytics"
    }

    override fun logException(throwable: Throwable) {
    }

    override fun log(message: String) {
    }

    override fun setUserId(userId: String?) {
    }

    override fun setCustomKey(key: String, value: String) {
    }

    override fun setCustomKey(key: String, value: Boolean) {
    }

    override fun setCustomKey(key: String, value: Int) {
    }

    override fun setCustomKey(key: String, value: Long) {
    }

    override fun setCustomKey(key: String, value: Double) {
    }

    override fun recordException(message: String, throwable: Throwable) {
    }
}

