package com.fiscal.compass.infrastructure.worker

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ListenableWorker
import androidx.work.WorkerParameters
import com.fiscal.compass.domain.sync.SyncCoordinator
import com.fiscal.compass.domain.sync.SyncResult
import com.google.firebase.auth.FirebaseAuthException
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.io.IOException

private const val TAG = "SyncWorker"

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val coordinator: SyncCoordinator
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        Log.d(TAG, "Starting synchronization work...")

        return try {
            when (val result = coordinator.syncAll()) {
                is SyncResult.Success -> {
                    Log.i(TAG, "Synchronization completed successfully.")
                    Result.success()
                }
                is SyncResult.PartialSuccess -> {
                    result.errors.forEach { error ->
                        Log.w(TAG, "Non-critical sync error: ${error.message}", error)
                    }
                    Log.i(TAG, "Synchronization completed with some partial errors.")
                    Result.success()
                }
                is SyncResult.Error -> {
                    Log.e(TAG, "Critical synchronization failure: ${result.cause.message}", result.cause)
                    handleFailure(result.cause)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error during synchronization", e)
            handleFailure(e)
        }
    }

    /**
     * Discriminates between transient and fatal errors.
     * Transient errors (IO, Network) trigger a retry with backoff.
     * Fatal errors (Auth, Security) stop the worker to prevent resource drain.
     */
    private fun handleFailure(throwable: Throwable): Result {
        return when (throwable) {
            is IOException -> {
                Log.w(TAG, "Transient error detected. Retrying work...")
                Result.retry()
            }
            is FirebaseAuthException, is SecurityException -> {
                Log.e(TAG, "Fatal security or authentication error. Stopping synchronization.")
                Result.failure()
            }
            else -> {
                Log.w(TAG, "Unknown error type. Defaulting to retry for potential recovery.")
                Result.retry()
            }
        }
    }
}
