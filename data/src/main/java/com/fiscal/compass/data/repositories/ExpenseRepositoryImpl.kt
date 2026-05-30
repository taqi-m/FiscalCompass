package com.fiscal.compass.data.repositories

import android.util.Log
import com.fiscal.compass.data.database.dao.ExpenseDao
import com.fiscal.compass.data.mappers.toDomain
import com.fiscal.compass.data.mappers.toExpenseEntity
import com.fiscal.compass.data.mappers.toExpenseDto
import com.fiscal.compass.data.mappers.toFirestoreMap
import com.fiscal.compass.data.network.RemoteUtil.ensureValidExpenseId
import com.fiscal.compass.data.network.RemoteUtil.generateExpenseId
import com.fiscal.compass.domain.interfaces.AuthService
import com.fiscal.compass.domain.model.ExpenseFull
import com.fiscal.compass.domain.model.ExpenseWithCategory
import com.fiscal.compass.domain.model.base.Expense
import com.fiscal.compass.domain.model.sync.SyncType
import com.fiscal.compass.domain.repository.ExpenseRepository
import com.fiscal.compass.domain.sync.SyncTimestampManager
import com.fiscal.compass.domain.sync.SyncTriggerProvider
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Calendar
import java.util.Date
import javax.inject.Inject

class ExpenseRepositoryImpl @Inject constructor(
    private val expenseDao: ExpenseDao,
    private val syncTriggerProvider: SyncTriggerProvider,
    private val firestore: FirebaseFirestore,
    private val timestampManager: SyncTimestampManager,
    private val authService: AuthService
) : ExpenseRepository {

    companion object {
        private const val TAG = "ExpenseRepository"
        private const val COLLECTION_NAME = "expenses"
    }

    override suspend fun addExpense(expense: Expense): Long {
        val newExpense = expense.toExpenseEntity()
        expenseDao.insert(newExpense)
        syncTriggerProvider.triggerDataChangeSync()
        return 0L
    }

    override suspend fun updateExpense(expense: Expense) {
        val existingExpense = expenseDao.getExpenseById(expense.expenseId)
            ?: throw IllegalArgumentException("Expense with id ${expense.expenseId} not found")
        
        val updatedExpense = expense.toExpenseEntity().copy(
            isDeleted = existingExpense.isDeleted,
            createdAt = existingExpense.createdAt,
            updatedAt = System.currentTimeMillis(),
            needsSync = true,
            isSynced = false
        )
        
        expenseDao.update(updatedExpense)
        syncTriggerProvider.triggerDataChangeSync()
    }

    override suspend fun deleteExpense(expense: Expense) {
        expenseDao.markExpenseAsDeleted(expense.expenseId, System.currentTimeMillis())
        syncTriggerProvider.triggerDataChangeSync()
    }

    override suspend fun deleteExpenseById(id: String) {
        expenseDao.markExpenseAsDeleted(id, System.currentTimeMillis())
        syncTriggerProvider.triggerDataChangeSync()
    }

    override suspend fun getExpenseById(id: String): Expense? {
        return expenseDao.getExpenseById(id)?.toDomain()
    }

    override suspend fun getAllExpenses(): Flow<List<Expense>> {
        return expenseDao.getAllExpenses().map {
            it.map { expenseEntity ->
                expenseEntity.toDomain()
            }
        }
    }

    override suspend fun getExpensesByMonth(month: Int, year: Int): Flow<List<Expense>> {
        return expenseDao.getExpensesByDateRangeForAllUsers(
            startDate = Calendar.getInstance().apply {
                set(Calendar.MONTH, month)
                set(Calendar.YEAR, year)
                set(Calendar.DAY_OF_MONTH, 1)
            }.time.time,
            endDate = Calendar.getInstance().apply {
                set(Calendar.MONTH, month)
                set(Calendar.YEAR, year)
                set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
            }.time.time
        ).map {
            it.map { expenseEntity ->
                expenseEntity.toDomain()
            }
        }
    }

    override suspend fun getExpensesByUser(userId: String): Flow<List<Expense>> {
        return expenseDao.getAllExpensesByUser(userId).map {
            it.map { expenseEntity ->
                expenseEntity.toDomain()
            }
        }
    }


    override suspend fun getExpensesWithCategory(userId: String): Flow<List<ExpenseWithCategory>> {
        return expenseDao.getExpensesWithCategory(userId).map {
            it.map { expenseItem ->
                expenseItem.toDomain()
            }
        }
    }

    override suspend fun getSingleFulExpenseById(id: String): ExpenseFull? {
        return expenseDao.getSingleFullExpense(id)?.toDomain()
    }

    override suspend fun getAllFiltered(
        userIds: List<String>?,
        personIds: List<String>?,
        categoryIds: List<String>?,
        startDate: Long?,
        endDate: Long?
    ): Flow<List<Expense>> {
        val finalUserIds = userIds?.takeIf { it.isNotEmpty() } ?: emptyList()
        val finalPersonIds = personIds?.takeIf { it.isNotEmpty() } ?: emptyList()
        val finalCategoryIds = categoryIds?.takeIf { it.isNotEmpty() } ?: emptyList()
        
        return expenseDao.getAllFullExpensesFiltered(
            userIds = finalUserIds,
            hasUserIds = finalUserIds.isNotEmpty(),
            personIds = finalPersonIds,
            hasPersonIds = finalPersonIds.isNotEmpty(),
            categoryIds = finalCategoryIds,
            hasCategoryIds = finalCategoryIds.isNotEmpty(),
            startDate = startDate,
            endDate = endDate
        ).map {
            it.map { expenseEntity ->
                expenseEntity.toDomain()
            }
        }
    }


    override fun getSumByDateRange(
        userId: String?,
        startDate: Long,
        endDate: Long
    ): Flow<Double> {
        val finalUserId = userId.takeIf { !it.isNullOrBlank() }
        return expenseDao.getExpenseSumByDateRange(finalUserId, startDate, endDate)
    }

    override fun getNextExpenseId(): String {
        val newExpenseId = generateExpenseId()
        val validExpenseId = ensureValidExpenseId(newExpenseId)
        return validExpenseId
    }

    override suspend fun sync(): Result<Unit> {
        return try {
            pushLocalChanges()
            pullRemoteChanges()

            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Sync structural error", e)
            Result.failure(e)
        }
    }

    private suspend fun pushLocalChanges() {
        val userId = authService.currentUserId ?: return
        val unsynced = expenseDao.getUnsyncedExpenses(userId)

        if (unsynced.isNotEmpty()) {
            Log.d(TAG, "Pushing ${unsynced.size} unsynced expenses")
            val syncTime = System.currentTimeMillis()
            unsynced.forEach { entity ->
                firestore.collection(COLLECTION_NAME)
                    .document(entity.expenseId)
                    .set(entity.toFirestoreMap(syncTime))
                    .await()

                expenseDao.update(entity.copy(isSynced = true, needsSync = false, lastSyncedAt = syncTime))
            }
        }
    }

    private suspend fun pullRemoteChanges() {
        val userId = authService.currentUserId ?: return
        val lastSync = timestampManager.getLastSyncTimestamp(SyncType.EXPENSES)
        val remoteChanges = firestore.collection(COLLECTION_NAME)
            .whereEqualTo("userId", userId)
            .whereGreaterThan("updatedAt", Timestamp(Date(lastSync)))
            .get()
            .await()

        if (!remoteChanges.isEmpty) {
            Log.d(TAG, "Found ${remoteChanges.size()} remote expense changes")
            remoteChanges.documents.forEach { doc ->
                val dto = doc.toExpenseDto() ?: return@forEach
                val remoteEntity = dto.toExpenseEntity()
                val localEntity = expenseDao.getExpenseById(remoteEntity.expenseId)

                if (localEntity == null) {
                    expenseDao.insert(remoteEntity)
                } else if (remoteEntity.updatedAt > localEntity.updatedAt) {
                    expenseDao.update(remoteEntity)
                }
            }
        }

        timestampManager.updateLastSyncTimestamp(SyncType.EXPENSES)
    }
}
